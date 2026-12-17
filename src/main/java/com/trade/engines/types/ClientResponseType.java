package com.trade.engines.types;

public enum ClientResponseType {
    INVALID,
    ACCEPTED,
    CANCELLED,
    FILLED,
    CANCEL_REJECTED;

    private static final ClientResponseType[] CACHE = values();

    public static ClientResponseType fromOrdinal(int ordinal) {
        return CACHE[ordinal];
    }
}
