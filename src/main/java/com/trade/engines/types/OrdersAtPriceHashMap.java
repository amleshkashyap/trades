package com.trade.engines.types;

import com.trade.engines.holders.MEOrder;
import com.trade.engines.holders.MEOrdersAtPrice;
import lombok.Data;

import java.util.ArrayList;

@Data
public class OrdersAtPriceHashMap {
    private ArrayList<MEOrdersAtPrice> ordersAtPrice = new ArrayList<>();

    public MEOrdersAtPrice get(int idx) {
        return this.ordersAtPrice.get(idx);
    }

    public void set(int idx, MEOrdersAtPrice ordersAtPrice) {
        this.ordersAtPrice.set(idx, ordersAtPrice);
    }

    public void add(MEOrdersAtPrice ordersAtPrice) {
        this.ordersAtPrice.add(ordersAtPrice);
    }

    public int size() {
        return this.ordersAtPrice.size();
    }
}