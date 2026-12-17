package com.trade.engines.types;

public enum MarketUpdateType {
    INVALID,
    ADD,
    MODIFY,
    CANCEL,
    TRADE;

    private static final MarketUpdateType[] CACHE = values();

    public static MarketUpdateType fromOrdinal(int ordinal) {
        return CACHE[ordinal];
    }
}
