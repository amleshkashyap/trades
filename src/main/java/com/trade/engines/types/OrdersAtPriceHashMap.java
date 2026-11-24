package com.trade.engines.types;

import com.trade.engines.holders.MEOrdersAtPrice;

import java.util.ArrayList;

public class OrdersAtPriceHashMap {
    private ArrayList<MEOrdersAtPrice> ordersAtPrice = new ArrayList<>(Constants.ME_MAX_PRICE_LEVELS);
}