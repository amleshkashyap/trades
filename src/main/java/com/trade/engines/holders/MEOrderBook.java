package com.trade.engines.holders;

import com.trade.engines.types.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MEOrderBook {
    private TickerId tickerId;
    private MatchingEngine matchingEngine = null;
    ClientOrderHashMap cidOidToOrder;
    MEOrdersAtPrice bidsByPrice;
    MEOrdersAtPrice asksByPrice;

    OrdersAtPriceHashMap priceOrdersAtPrice;
    MEClientResponse clientResponse;
    MEMarketUpdate marketUpdate;

    OrderId nextMarketOrderId = new OrderId(1);

    // MemPool<MEOrdersAtPrice> orderAtPricePool;
    // MemPool<MEOrder> orderPool;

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
        clientResponse = new MEClientResponse(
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
        } else {
            MEOrder firstOrder = ordersAtPrice.getFirstMeOrder();
            firstOrder.getPrevOrder().setNextOrder(order);
            order.setPrevOrder(firstOrder.getPrevOrder());
            order.setNextOrder(firstOrder);
            firstOrder.setPrevOrder(order);
        }
    }

    public void addOrdersAtPrice(MEOrdersAtPrice newOrdersAtPrice) {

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
            Qty newMarketOrderId
    ) {
        return 0;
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
        // call sendClientResponse() twice - one for each of bid and ask clients
        // call sendMarketUpdate()
        //   - one for TRADE (some transaction happened)
        //   - second for MODIFY or CANCEL based on whether some or all quantity was fulfilled
        return null;
    }
}
