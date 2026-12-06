package com.trade.engines.types;

import com.trade.engines.holders.MEOrderBook;

import java.util.ArrayList;

public class OrderBookHashMap {
    private ArrayList<MEOrderBook> orderBookHashMap = new ArrayList<>();

    public OrderBookHashMap() {
        //
    }

    public MEOrderBook get(int idx) {
        return this.orderBookHashMap.get(idx);
    }

    public void set(int idx, MEOrderBook orderBook) {
        this.orderBookHashMap.set(idx, orderBook);
    }

    public void add(MEOrderBook orderBook) {
        this.orderBookHashMap.add(orderBook);
    }

    public int size() {
        return this.orderBookHashMap.size();
    }
}