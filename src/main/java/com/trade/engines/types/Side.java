package com.trade.engines.types;

public enum Side {
    INVALID,
    BUY,
    SELL;

    private static final Side[] CACHE = values();

    public static Side fromOrdinal(int ordinal) {
        return CACHE[ordinal];
    }
}