package com.trade.engines.holders;

import com.trade.engines.types.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Data
@AllArgsConstructor
public class MEOrderBook {
    private TickerId tickerId;
    private MatchingEngine matchingEngine = null;
    ClientOrderHashMap cidOidToOrder = new ClientOrderHashMap();
    MEOrdersAtPrice bidsByPrice;
    MEOrdersAtPrice asksByPrice;

    OrdersAtPriceHashMap priceOrdersAtPrice = new OrdersAtPriceHashMap();
    MEClientResponse clientResponse;
    MEMarketUpdate marketUpdate;

    OrderId nextMarketOrderId = new OrderId(1);

    // MemPool<MEOrdersAtPrice> orderAtPricePool;
    // MemPool<MEOrder> orderPool;

    public MEOrderBook(MatchingEngine matchingEngine) {
        for (int i = 0; i < Constants.ME_MAX_PRICE_LEVELS; i++) {
            this.priceOrdersAtPrice.add(null);
        }
        for (int i = 0; i < Constants.ME_MAX_NUM_CLIENTS; i++) {
            this.cidOidToOrder.add(new OrderHashMap());
        }
        this.matchingEngine = matchingEngine;
    }

    public OrderId generateNewMarketOrderId() {
        return new OrderId();
    }

    public int priceToIndex(Price price) {
        return (int) price.getPrice() % Constants.ME_MAX_PRICE_LEVELS;
    }

    public MEOrdersAtPrice getOrdersAtPrice(Price price) {
        return this.priceOrdersAtPrice.getOrdersAtPrice().get(this.priceToIndex(price));
    }


    public void add(
            ClientId clientId,
            OrderId clientOrderId,
            TickerId tickerId,
            Side side,
            Price price,
            Qty qty
    ) {
        OrderId newMarketOrderId = this.generateNewMarketOrderId();
        this.clientResponse = new MEClientResponse(
                ClientResponseType.ACCEPTED,
                clientId,
                tickerId,
                clientOrderId,
                newMarketOrderId,
                side,
                price,
                new Qty(0),
                qty
        );
        this.matchingEngine.sendClientResponse((this.clientResponse));
        Qty leavesQty = new Qty(this.checkForMatch(
                clientId,
                clientOrderId,
                tickerId,
                side,
                price,
                qty,
                newMarketOrderId
        ));
        if (Objects.nonNull(leavesQty)) {
            Priority priority = this.getNextPriority(price);
            MEOrder order = new MEOrder(
                    tickerId,
                    clientId,
                    clientOrderId,
                    newMarketOrderId,
                    side,
                    price,
                    leavesQty,
                    priority,
                    null,
                    null
            );
            this.addOrder(order);
            this.marketUpdate = new MEMarketUpdate(
                    MarketUpdateType.ADD,
                    newMarketOrderId,
                    tickerId,
                    side,
                    price,
                    leavesQty,
                    priority
            );
            this.matchingEngine.sendMarketUpdate(this.marketUpdate);
        }
    }

    public Priority getNextPriority(Price price) {
        MEOrdersAtPrice ordersAtPrice = this.getOrdersAtPrice(price);
        if (Objects.isNull(ordersAtPrice)) {
            return new Priority(1L);
        }
        return new Priority(ordersAtPrice
                .getFirstMeOrder()
                .getPrevOrder()
                .getPriority()
                .getPriority() + 1);
    }

    public void addOrder(MEOrder order) {
        MEOrdersAtPrice ordersAtPrice = this.getOrdersAtPrice(order.getPrice());
        if (Objects.isNull(ordersAtPrice)) {
            order.setNextOrder(order);
            order.setPrevOrder(order);
            MEOrdersAtPrice newOrdersAtPrice = new MEOrdersAtPrice(
                    order.getSide(),
                    order.getPrice(),
                    order,
                    null,
                    null
            );
            this.addOrdersAtPrice(newOrdersAtPrice);
        } else {
            MEOrder firstOrder = ordersAtPrice.getFirstMeOrder();
            firstOrder.getPrevOrder().setNextOrder(order);
            order.setPrevOrder(firstOrder.getPrevOrder());
            order.setNextOrder(firstOrder);
            firstOrder.setPrevOrder(order);
        }
        this.cidOidToOrder.get(order.getClientId().getClientId()).set(order.getClientOrderId().getOrderId(), order);
    }

    public void addOrdersAtPrice(MEOrdersAtPrice newOrdersAtPrice) {
        this.priceOrdersAtPrice.set(this.priceToIndex(newOrdersAtPrice.getPrice()), newOrdersAtPrice);
        var bestOrdersByPrice = newOrdersAtPrice.getSide() == Side.BUY ? this.bidsByPrice : this.asksByPrice;
        if(Objects.isNull(bestOrdersByPrice)) {
            if (newOrdersAtPrice.getSide() == Side.BUY) {
                this.bidsByPrice = newOrdersAtPrice;
            } else {
                this.asksByPrice = newOrdersAtPrice;
            }
        } else {
            var target = bestOrdersByPrice;
            boolean addAfter = ((newOrdersAtPrice.getSide() == Side.SELL &&
                    newOrdersAtPrice.getPrice().getPrice() > target.getPrice().getPrice()) ||
                    (newOrdersAtPrice.getSide() == Side.BUY &&
                            newOrdersAtPrice.getPrice().getPrice() < target.getPrice().getPrice()));
            if (addAfter) {
                target = target.getNextEntry();
                addAfter = ((newOrdersAtPrice.getSide() == Side.SELL &&
                        newOrdersAtPrice.getPrice().getPrice() > target.getPrice().getPrice()) ||
                        (newOrdersAtPrice.getSide() == Side.BUY &&
                                newOrdersAtPrice.getPrice().getPrice() < target.getPrice().getPrice()));
            }
            while(addAfter && !Objects.equals(target, bestOrdersByPrice)) {
                addAfter = ((newOrdersAtPrice.getSide() == Side.SELL &&
                        newOrdersAtPrice.getPrice().getPrice() > target.getPrice().getPrice()) ||
                        (newOrdersAtPrice.getSide() == Side.BUY &&
                                newOrdersAtPrice.getPrice().getPrice() < target.getPrice().getPrice()));
                if (addAfter) {
                    target = target.getNextEntry();
                }
            }

            if (addAfter) {
                if (Objects.equals(target, bestOrdersByPrice)) {
                    target = bestOrdersByPrice.getPrevEntry();
                }
                newOrdersAtPrice.setPrevEntry(target);
                target.getNextEntry().setPrevEntry(newOrdersAtPrice);
                newOrdersAtPrice.setNextEntry(target.getNextEntry());
                target.setNextEntry(newOrdersAtPrice);
            } else {
                newOrdersAtPrice.setPrevEntry(target.getPrevEntry());
                newOrdersAtPrice.setNextEntry(target);
                target.getPrevEntry().setNextEntry(newOrdersAtPrice);
                target.setPrevEntry(newOrdersAtPrice);
                if ((newOrdersAtPrice.getSide() == Side.BUY &&
                        newOrdersAtPrice.getPrice().getPrice() > bestOrdersByPrice.getPrice().getPrice()) ||
                        newOrdersAtPrice.getSide() == Side.SELL &&
                                newOrdersAtPrice.getPrice().getPrice() < bestOrdersByPrice.getPrice().getPrice()) {
                    if (target.getNextEntry() == bestOrdersByPrice) {
                        target.setNextEntry(newOrdersAtPrice);
                    }
                    if (newOrdersAtPrice.getSide() == Side.BUY) {
                        this.bidsByPrice = newOrdersAtPrice;
                    } else {
                        this.asksByPrice = newOrdersAtPrice;
                    }
                }
            }
        }
    }

    public void cancel(
            ClientId clientId,
            OrderId orderId,
            TickerId tickerId
    ) {
        boolean isCancellable = (clientId.getClientId() < this.cidOidToOrder.size());
        MEOrder exchangeOrder = null;
        if (isCancellable) {
            OrderHashMap coItr = this.cidOidToOrder.get(clientId.getClientId());
            exchangeOrder = coItr.get(orderId.getOrderId());
            isCancellable = (Objects.nonNull(exchangeOrder));
        }

        if(!isCancellable) {
            this.clientResponse = new MEClientResponse(
                    ClientResponseType.CANCEL_REJECTED,
                    clientId,
                    tickerId,
                    orderId,
                    OrderId.OrderId_INVALID,
                    Side.INVALID,
                    Price.Price_INVALID,
                    Qty.Qty_INVALID,
                    Qty.Qty_INVALID
            );
        } else {
            this.clientResponse = new MEClientResponse(
                    ClientResponseType.CANCELLED,
                    clientId,
                    tickerId,
                    orderId,
                    exchangeOrder.getMarketOrderId(),
                    exchangeOrder.getSide(),
                    exchangeOrder.getPrice(),
                    Qty.Qty_INVALID,
                    exchangeOrder.getQty()
            );

            this.marketUpdate = new MEMarketUpdate(
                    MarketUpdateType.CANCEL,
                    exchangeOrder.getMarketOrderId(),
                    tickerId,
                    exchangeOrder.getSide(),
                    exchangeOrder.getPrice(),
                    new Qty(0),
                    exchangeOrder.getPriority()
            );

            this.removeOrder(exchangeOrder);
            this.matchingEngine.sendMarketUpdate(this.marketUpdate);
        }
        this.matchingEngine.sendClientResponse(this.clientResponse);
    }

    public void removeOrder(MEOrder order) {
        MEOrdersAtPrice ordersAtPrice = this.getOrdersAtPrice(order.getPrice());

        if (Objects.equals(order.getPrevOrder(), order)) {
            this.removeOrdersAtPrice(order.getSide(), order.getPrice());
        } else {
            final MEOrder orderBefore = order.getPrevOrder();
            final MEOrder orderAfter = order.getNextOrder();
            orderBefore.setNextOrder(orderAfter);
            orderAfter.setPrevOrder(orderBefore);

            if (Objects.equals(ordersAtPrice.getFirstMeOrder(), order)) {
                ordersAtPrice.setFirstMeOrder(orderAfter);
            }
            order.setPrevOrder(null);
            order.setNextOrder(null);
        }
        this.cidOidToOrder.get(order.getClientId().getClientId()).set(order.getClientOrderId().getOrderId(), null);
    }

    public void removeOrdersAtPrice(
            Side side,
            Price price
    ) {
        MEOrdersAtPrice bestOrdersByPrice = (side == Side.BUY ? this.bidsByPrice : this.asksByPrice);
        MEOrdersAtPrice ordersAtPrice = this.getOrdersAtPrice(price);
        if (Objects.equals(ordersAtPrice.getNextEntry(), ordersAtPrice)) {
            if (side == Side.BUY) {
                this.bidsByPrice = null;
            } else {
                this.asksByPrice = null;
            }
        } else {
            ordersAtPrice.getPrevEntry().setNextEntry(ordersAtPrice.getNextEntry());
            ordersAtPrice.getNextEntry().setPrevEntry(ordersAtPrice.getPrevEntry());
            if (Objects.equals(ordersAtPrice, bestOrdersByPrice)) {
                if (side == Side.BUY) {
                    this.bidsByPrice = ordersAtPrice.getNextEntry();
                } else {
                    this.asksByPrice = ordersAtPrice.getNextEntry();
                }
            }
            ordersAtPrice.setPrevEntry(null);
            ordersAtPrice.setNextEntry(null);
        }
        this.priceOrdersAtPrice.set(this.priceToIndex(price), null);
    }

    public long checkForMatch(
            ClientId clientId,
            OrderId clientOrderId,
            TickerId tickerId,
            Side side,
            Price price,
            Qty qty,
            OrderId newMarketOrderId
    ) {
        Qty leavesQty = qty;
        if (Objects.equals(side, Side.BUY)) {
            while(leavesQty.getQty() > 0 && this.asksByPrice != null) {
                MEOrder askItr = this.asksByPrice.getFirstMeOrder();
                if (price.getPrice() < askItr.getPrice().getPrice()) {
                    break;
                }
                leavesQty = this.match(
                        tickerId,
                        clientId,
                        side,
                        clientOrderId,
                        newMarketOrderId,
                        askItr,
                        leavesQty
                );
            }
        } else if (Objects.equals(side, Side.SELL)) {
            while(leavesQty.getQty() > 0 && this.bidsByPrice != null) {
                MEOrder bidItr = this.bidsByPrice.getFirstMeOrder();
                if(price.getPrice() > bidItr.getPrice().getPrice()) {
                    break;
                }
                leavesQty = this.match(
                        tickerId,
                        clientId,
                        side,
                        clientOrderId,
                        newMarketOrderId,
                        bidItr,
                        leavesQty
                );
            }
        }
        return leavesQty.getQty();
    }

    public Qty match(
            TickerId tickerId,
            ClientId clientId,
            Side side,
            OrderId clientOrderId,
            OrderId newMarketOrderId,
            MEOrder meOrders,
            Qty leavesQty
    ) {
        MEOrder order = meOrders;
        Qty orderQty = order.getQty();
        Qty fillQty = leavesQty;
        if (leavesQty.getQty() > orderQty.getQty()) {
            fillQty = orderQty;
        }
        leavesQty.setQty(leavesQty.getQty() - fillQty.getQty());
        orderQty.setQty(orderQty.getQty() - fillQty.getQty());

        this.clientResponse = new MEClientResponse(
                ClientResponseType.FILLED,
                clientId,
                tickerId,
                clientOrderId,
                newMarketOrderId,
                side,
                meOrders.getPrice(),
                fillQty,
                leavesQty
        );
        this.matchingEngine.sendClientResponse(this.clientResponse);

        this.clientResponse = new MEClientResponse(
                ClientResponseType.FILLED,
                order.getClientId(),
                tickerId,
                order.getClientOrderId(),
                order.getMarketOrderId(),
                order.getSide(),
                meOrders.getPrice(),
                fillQty,
                order.getQty()
        );
        this.matchingEngine.sendClientResponse(this.clientResponse);

        this.marketUpdate = new MEMarketUpdate(
                MarketUpdateType.TRADE,
                OrderId.OrderId_INVALID,
                tickerId,
                side,
                meOrders.getPrice(),
                fillQty,
                Priority.Priority_INVALID
        );
        this.matchingEngine.sendMarketUpdate(this.marketUpdate);

        if(Objects.isNull(orderQty)) {
            this.marketUpdate = new MEMarketUpdate(
                    MarketUpdateType.CANCEL,
                    order.getMarketOrderId(),
                    tickerId,
                    order.getSide(),
                    order.getPrice(),
                    orderQty,
                    Priority.Priority_INVALID
            );
            this.matchingEngine.sendMarketUpdate(this.marketUpdate);
            this.removeOrder(order);
        } else {
            this.marketUpdate = new MEMarketUpdate(
                    MarketUpdateType.MODIFY,
                    order.getMarketOrderId(),
                    tickerId,
                    order.getSide(),
                    order.getPrice(),
                    order.getQty(),
                    order.getPriority()
            );
            this.matchingEngine.sendMarketUpdate(this.marketUpdate);
        }

        return leavesQty;
    }
}
