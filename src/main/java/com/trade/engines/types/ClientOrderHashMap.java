package com.trade.engines.types;

public class ClientOrderHashMap {
    private OrderHashMap[] clientOrderHashMap;

    public ClientOrderHashMap() {
        this.clientOrderHashMap = new OrderHashMap[Constants.ME_MAX_NUM_CLIENTS];
        for (int i = 0; i < Constants.ME_MAX_NUM_CLIENTS; i++) {
            this.set(i, new OrderHashMap());
        }
    }

    public OrderHashMap get(int idx) {
        return this.clientOrderHashMap[idx];
    }

    public void set(int idx, OrderHashMap orderHashMap) {
        this.clientOrderHashMap[idx] = orderHashMap;
    }

    public int size() {
        return this.clientOrderHashMap.length;
    }
}
