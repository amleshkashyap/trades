package com.trade.engines.types;

import java.util.ArrayList;

public class ClientOrderHashMap {
    private ArrayList<OrderHashMap> clientOrderHashMap = new ArrayList<>();

    public ClientOrderHashMap() {
        for (int i = 0; i < Constants.ME_MAX_ORDER_IDS; i++) {
            this.clientOrderHashMap.add(new OrderHashMap());
        }
    }

    public OrderHashMap get(int idx) {
        return this.clientOrderHashMap.get(idx);
    }

    public void add(OrderHashMap orderHashMap) {
        this.clientOrderHashMap.add(orderHashMap);
    }

    public void set(int idx, OrderHashMap orderHashMap) {
        this.clientOrderHashMap.set(idx, orderHashMap);
    }

    public int size() {
        return this.clientOrderHashMap.size();
    }
}
