package com.trade.engines.holders;

import com.trade.engines.flyweights.ClientRequestFlyweight;
import com.trade.engines.flyweights.ClientResponseFlyweight;
import com.trade.engines.flyweights.MarketUpdateFlyweight;
import com.trade.engines.types.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.util.Objects;

@Data
@AllArgsConstructor
public class MEOrderBook {
    private TickerId tickerId;
    private MatchingEngine matchingEngine;
    ClientOrderHashMap cidOidToOrder;
    // Buy - always points to the highest price MEOrdersAtPrice a buyer is willing to pay
    MEOrdersAtPrice bidsByPrice;
    // Sell - always points to the lowest price MEOrdersAtPrice a seller is accepting
    MEOrdersAtPrice asksByPrice;

    OrdersAtPriceHashMap priceOrdersAtPriceForAsks;
    OrdersAtPriceHashMap priceOrdersAtPriceForBids;
    MEClientResponse clientResponse;
    MEMarketUpdate marketUpdate;

    OrderId nextMarketOrderId = new OrderId(0);

    // MemPool<MEOrdersAtPrice> orderAtPricePool;
    // MemPool<MEOrder> orderPool;

    public MEOrderBook(MatchingEngine matchingEngine) {
        this.cidOidToOrder = new ClientOrderHashMap();
        this.priceOrdersAtPriceForAsks = new OrdersAtPriceHashMap();
        this.priceOrdersAtPriceForBids = new OrdersAtPriceHashMap();
        this.matchingEngine = matchingEngine;
    }

    private OrdersAtPriceHashMap getOrdersAtPriceMap(Side side) {
        return (side == Side.SELL) ? this.priceOrdersAtPriceForAsks : this.priceOrdersAtPriceForBids;
    }

    private MEOrdersAtPrice getAskOrBidAtPrice(Side side) {
        return this.isBuyOrder(side) ? this.bidsByPrice : this.asksByPrice;
    }

    private boolean isSellOrder(Side side) {
        return (Objects.equals(side, Side.SELL));
    }

    private boolean isBuyOrder(Side side) {
        return (Objects.equals(side, Side.BUY));
    }

    public OrderId generateNewMarketOrderId() {
        this.nextMarketOrderId.setOrderId(this.nextMarketOrderId.getOrderId() + 1);
        return this.nextMarketOrderId;
    }

    public int priceToIndex(Price price) {
        return price.getPrice() % Constants.ME_MAX_PRICE_LEVELS;
    }

    public MEOrdersAtPrice getOrdersAtPrice(Price price, Side side) {
        return this.getOrdersAtPriceMap(side).get(this.priceToIndex(price));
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
        this.buildAndSendClientResponse(
                ClientResponseType.ACCEPTED,
                clientId,
                tickerId,
                clientOrderId,
                newMarketOrderId,
                side,
                price,
                new Qty(0L),
                qty
        );
        Qty leavesQty = new Qty(this.checkForMatch(
                clientId,
                clientOrderId,
                tickerId,
                side,
                price,
                qty,
                newMarketOrderId
        ));
        if (leavesQty.getQty() > 0L) {
            Priority priority = this.getNextPriority(price, side);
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
            order.setNextOrder(order);
            order.setPrevOrder(order);
            this.addOrder(order);
            this.buildAndSendMarketUpdate(
                    MarketUpdateType.ADD,
                    newMarketOrderId,
                    tickerId,
                    side,
                    price,
                    leavesQty,
                    priority
            );
        }
    }

    public void buildAndSendClientResponse(
            ClientResponseType clientResponseType,
            ClientId clientId,
            TickerId tickerId,
            OrderId clientOrderId,
            OrderId newMarketOrderId,
            Side side,
            Price price,
            Qty execQty,
            Qty leavesQty
    ) {
        Arena arena = Arena.ofShared();
        MemorySegment segment = arena.allocate(ClientResponseFlyweight.byteSize());

        ClientResponseFlyweight response = new ClientResponseFlyweight();

        response.wrap(segment);
        response.setType(clientResponseType);
        response.setClientId(clientId.getClientId());
        response.setTickerId(tickerId.getTickerId());
        response.setClientOrderId(clientOrderId.getOrderId());
        response.setMarketOrderId(newMarketOrderId.getOrderId());
        response.setSide(side);
        response.setPrice(price.getPrice());
        response.setExecQty(execQty.getQty());
        response.setLeavesQty(leavesQty.getQty());

        this.clientResponse = new MEClientResponse(arena, segment);
        this.matchingEngine.sendClientResponse(this.clientResponse);
    }

    public void buildAndSendMarketUpdate(
            MarketUpdateType marketUpdateType,
            OrderId orderId,
            TickerId tickerId,
            Side side,
            Price price,
            Qty qty,
            Priority priority
    ) {
        Arena arena = Arena.ofShared();
        MemorySegment segment = arena.allocate(MarketUpdateFlyweight.byteSize());

        MarketUpdateFlyweight response = new MarketUpdateFlyweight();

        response.wrap(segment);
        response.setType(marketUpdateType);
        response.setOrderId(orderId.getOrderId());
        response.setTickerId(tickerId.getTickerId());
        response.setSide(side);
        response.setPrice(price.getPrice());
        response.setQty(qty.getQty());
        response.setPriority(priority.getPriority());

        this.marketUpdate = new MEMarketUpdate(arena, segment);
        this.matchingEngine.sendMarketUpdate(this.marketUpdate);
    }

    public Priority getNextPriority(Price price, Side side) {
        MEOrdersAtPrice ordersAtPrice = this.getOrdersAtPrice(price, side);
        if (Objects.isNull(ordersAtPrice)) {
            return new Priority(1L);
        }
        return new Priority(ordersAtPrice
                .getFirstMeOrder()
                .getPrevOrder()
                .getPriority()
                .getPriority() + 1L);
    }

    public void addOrder(MEOrder order) {
        MEOrdersAtPrice ordersAtPrice = this.getOrdersAtPrice(order.getPrice(), order.getSide());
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
            newOrdersAtPrice.setNextEntry(newOrdersAtPrice);
            newOrdersAtPrice.setPrevEntry(newOrdersAtPrice);
            this.addOrdersAtPrice(newOrdersAtPrice);
        } else {
            MEOrder firstOrder = ordersAtPrice.getFirstMeOrder();
            firstOrder.getPrevOrder().setNextOrder(order);
            order.setPrevOrder(firstOrder.getPrevOrder());
            order.setNextOrder(firstOrder);
            firstOrder.setPrevOrder(order);
        }
        this.cidOidToOrder
                .get(order.getClientId().getClientId())
                .set(order.getClientOrderId().getOrderId(), order);
    }

    public void addOrdersAtPrice(MEOrdersAtPrice newOrdersAtPrice) {
        this.getOrdersAtPriceMap(newOrdersAtPrice.getSide())
                .set(this.priceToIndex(newOrdersAtPrice.getPrice()), newOrdersAtPrice);

        if (this.isBuyOrder(newOrdersAtPrice.getSide())) {
            if (Objects.isNull(this.bidsByPrice)) {
                this.bidsByPrice = newOrdersAtPrice;
            } else {
                this.addBuyOrderAtPrice(newOrdersAtPrice);
            }
        } else {
            if (Objects.isNull(this.asksByPrice)) {
                this.asksByPrice = newOrdersAtPrice;
            } else {
                this.addSellOrderAtPrice(newOrdersAtPrice);
            }
        }
    }

    private boolean addBuyOrderAfter(MEOrdersAtPrice ordersAtPrice, MEOrdersAtPrice target) {
        return (ordersAtPrice.getPrice().getPrice() < target.getPrice().getPrice());
    }

    public void addBuyOrderAtPrice(MEOrdersAtPrice newOrdersAtPrice) {
        MEOrdersAtPrice target = this.bidsByPrice;
        MEOrdersAtPrice bestOrdersByPrice = this.bidsByPrice;

        boolean addAfter = this.addBuyOrderAfter(newOrdersAtPrice, target);
        if (addAfter) {
            target = target.getNextEntry();
            addAfter = this.addBuyOrderAfter(newOrdersAtPrice, target);
        }

        while(Objects.equals(addAfter, true) && !Objects.equals(target, bestOrdersByPrice)) {
            addAfter = this.addBuyOrderAfter(newOrdersAtPrice, target);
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
            if (newOrdersAtPrice.getPrice().getPrice() > bestOrdersByPrice.getPrice().getPrice()) {
                if (target.getNextEntry() == bestOrdersByPrice) {
                    target.setNextEntry(newOrdersAtPrice);
                }
                this.bidsByPrice = newOrdersAtPrice;
            }
        }
    }

    private boolean addSellOrderAfter(MEOrdersAtPrice ordersAtPrice, MEOrdersAtPrice target) {
        return (ordersAtPrice.getPrice().getPrice() > target.getPrice().getPrice());
    }

    public void addSellOrderAtPrice(MEOrdersAtPrice newOrdersAtPrice) {
        MEOrdersAtPrice target = this.asksByPrice;
        MEOrdersAtPrice bestOrdersByPrice = this.asksByPrice;

        boolean addAfter = this.addSellOrderAfter(newOrdersAtPrice, target);
        if (addAfter) {
            target = target.getNextEntry();
            addAfter = this.addSellOrderAfter(newOrdersAtPrice, target);
        }
        while(Objects.equals(addAfter, true) && !Objects.equals(target, bestOrdersByPrice)) {
            addAfter = this.addSellOrderAfter(newOrdersAtPrice, target);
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
            if (newOrdersAtPrice.getPrice().getPrice() < bestOrdersByPrice.getPrice().getPrice()) {
                if (target.getNextEntry() == bestOrdersByPrice) {
                    target.setNextEntry(newOrdersAtPrice);
                }
                this.asksByPrice = newOrdersAtPrice;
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
            this.buildAndSendClientResponse(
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
            this.buildAndSendClientResponse(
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
            this.buildAndSendMarketUpdate(
                    MarketUpdateType.CANCEL,
                    exchangeOrder.getMarketOrderId(),
                    tickerId,
                    exchangeOrder.getSide(),
                    exchangeOrder.getPrice(),
                    new Qty(0L),
                    exchangeOrder.getPriority()
            );
            this.removeOrder(exchangeOrder);
        }
    }

    public void removeOrder(MEOrder order) {
        MEOrdersAtPrice ordersAtPrice = this.getOrdersAtPrice(order.getPrice(), order.getSide());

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
        OrderHashMap orderHashMap = this.cidOidToOrder.get(order.getClientId().getClientId());
        orderHashMap.set(order.getClientOrderId().getOrderId(), null);
    }

    public void removeOrdersAtPrice(
            Side side,
            Price price
    ) {
        MEOrdersAtPrice bestOrdersByPrice = this.getAskOrBidAtPrice(side);
        MEOrdersAtPrice ordersAtPrice = this.getOrdersAtPrice(price, side);
        if (Objects.equals(ordersAtPrice.getNextEntry(), ordersAtPrice)) {
            if (this.isBuyOrder(side)) {
                this.bidsByPrice = null;
            } else {
                this.asksByPrice = null;
            }
        } else {
            ordersAtPrice.getPrevEntry().setNextEntry(ordersAtPrice.getNextEntry());
            ordersAtPrice.getNextEntry().setPrevEntry(ordersAtPrice.getPrevEntry());
            if (Objects.equals(ordersAtPrice, bestOrdersByPrice)) {
                if (this.isBuyOrder(side)) {
                    this.bidsByPrice = ordersAtPrice.getNextEntry();
                } else {
                    this.asksByPrice = ordersAtPrice.getNextEntry();
                }
            }
            ordersAtPrice.setPrevEntry(null);
            ordersAtPrice.setNextEntry(null);
        }
        this.getOrdersAtPriceMap(side).set(this.priceToIndex(price), null);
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
        if (this.isBuyOrder(side)) {
            while(leavesQty.getQty() > 0L && Objects.nonNull(this.asksByPrice)) {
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
        } else {
            while(leavesQty.getQty() > 0L && Objects.nonNull(this.bidsByPrice)) {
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
        Qty fillQty = new Qty(leavesQty.getQty());
        if (leavesQty.getQty() > orderQty.getQty()) {
            fillQty.setQty(orderQty.getQty());
        }
        leavesQty.setQty(leavesQty.getQty() - fillQty.getQty());
        orderQty.setQty(orderQty.getQty() - fillQty.getQty());

        this.buildAndSendClientResponse(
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

        this.buildAndSendClientResponse(
                ClientResponseType.FILLED,
                order.getClientId(),
                tickerId,
                order.getClientOrderId(),
                order.getMarketOrderId(),
                order.getSide(),
                meOrders.getPrice(),
                fillQty,
                orderQty
        );

        this.buildAndSendMarketUpdate(
                MarketUpdateType.TRADE,
                newMarketOrderId,
                tickerId,
                side,
                meOrders.getPrice(),
                fillQty,
                Priority.Priority_INVALID
        );

        if(Objects.equals(orderQty.getQty(), 0L)) {
            this.buildAndSendMarketUpdate(
                    MarketUpdateType.CANCEL,
                    order.getMarketOrderId(),
                    tickerId,
                    order.getSide(),
                    order.getPrice(),
                    orderQty,
                    Priority.Priority_INVALID
            );
            this.removeOrder(order);
        } else {
            this.buildAndSendMarketUpdate(
                    MarketUpdateType.MODIFY,
                    order.getMarketOrderId(),
                    tickerId,
                    order.getSide(),
                    order.getPrice(),
                    order.getQty(),
                    order.getPriority()
            );
        }

        return leavesQty;
    }
}
