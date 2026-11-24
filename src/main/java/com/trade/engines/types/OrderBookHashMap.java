package com.trade.engines.types;

import com.trade.engines.holders.MEOrderBook;

import java.util.ArrayList;

public class OrderBookHashMap {
    private ArrayList<MEOrderBook> orderBookHashMap = new ArrayList<>(Constants.ME_MAX_TICKERS);
}