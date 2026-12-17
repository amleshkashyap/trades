package com.trade.engines.types;

import com.trade.engines.holders.MEOrder;

public class OrderHashMap {
    private MEOrder[] orderHashMap;

    public OrderHashMap() {
        this.orderHashMap = new MEOrder[Constants.ME_MAX_ORDER_IDS + 1];
    }

    public MEOrder get(int idx) {
        return this.orderHashMap[idx];
    }

    public void set(int idx, MEOrder order) {
        this.orderHashMap[idx] = order;
    }

    public int size() {
        return this.orderHashMap.length;
    }
}
