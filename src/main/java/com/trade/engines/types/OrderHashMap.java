package com.trade.engines.types;

import com.trade.engines.holders.MEOrder;

import java.util.ArrayList;

public class OrderHashMap {
    private ArrayList<MEOrder> orderHashMap = new ArrayList<>();

    public OrderHashMap() {
        for (int i = 0; i < Constants.ME_MAX_ORDER_IDS; i++) {
            this.orderHashMap.add(null);
        }
    }

    public MEOrder get(int idx) {
        return this.orderHashMap.get(idx);
    }

    public void set(int idx, MEOrder order) {
        this.orderHashMap.set(idx, order);
    }

    public int size() {
        return this.orderHashMap.size();
    }
}
