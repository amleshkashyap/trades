package com.trade.engines.holders;

import com.trade.engines.types.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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

    OrderId nextMarketOrderId = new OrderId(1L);

    // MemPool<MEOrdersAtPrice> orderAtPricePool;
    // MemPool<MEOrder> orderPool;


    public void add(
            ClientId clientId,
            OrderId clientOrderId,
            TickerId tickerId,
            Side side,
            Price price,
            Qty qty
    ) {

    }

    public Priority getNextPriority(Price price) {
        return null;
    }

    public void addOrder(MEOrder order) {

    }

    public void addOrdersAtPrice(MEOrdersAtPrice newOrdersAtPrice) {

    }

    public void cancel(
            ClientId clientId,
            OrderId orderId,
            TickerId tickerId
    ) {

    }

    public void removeOrder(MEOrder order) {

    }

    public void removeOrdersAtPrice(
            Side side,
            Price price
    ) {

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
        return null;
    }
}
