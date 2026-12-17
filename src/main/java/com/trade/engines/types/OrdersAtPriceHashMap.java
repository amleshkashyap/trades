package com.trade.engines.types;

import com.trade.engines.holders.MEOrdersAtPrice;
import lombok.Data;

@Data
public class OrdersAtPriceHashMap {
    private MEOrdersAtPrice[] ordersAtPrice;

    public OrdersAtPriceHashMap() {
        this.ordersAtPrice = new MEOrdersAtPrice[Constants.ME_MAX_PRICE_LEVELS + 1];
    }

    public MEOrdersAtPrice get(int idx) {
        return this.ordersAtPrice[idx];
    }

    public void set(int idx, MEOrdersAtPrice ordersAtPrice) {
        this.ordersAtPrice[idx] = ordersAtPrice;
    }

    public int size() {
        return this.ordersAtPrice.length;
    }
}