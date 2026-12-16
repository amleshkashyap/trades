package com.trade.engines.types;

import com.trade.engines.holders.MEOrderBook;

public class OrderBookHashMap {
    private MEOrderBook[] orderBookHashMap;

    public OrderBookHashMap() {
        this.orderBookHashMap = new MEOrderBook[Constants.ME_MAX_TICKERS];
    }

    public MEOrderBook get(int idx) {
        return this.orderBookHashMap[idx];
    }

    public void set(int idx, MEOrderBook orderBook) {
        this.orderBookHashMap[idx] = orderBook;
    }

    public int size() {
        return this.orderBookHashMap.length;
    }
}