package com.trade.engines.types;

import java.util.ArrayList;

public class ClientOrderHashMap {
    private ArrayList<OrderHashMap> clientOrderHashMap = new ArrayList<>(Constants.ME_MAX_NUM_CLIENTS);

    public OrderHashMap get(int idx) {
        return this.clientOrderHashMap.get(idx);
    }

    public void set(int idx, OrderHashMap orderHashMap) {
        this.clientOrderHashMap.set(idx, orderHashMap);
    }

    public int size() {
        return this.clientOrderHashMap.size();
    }
}
