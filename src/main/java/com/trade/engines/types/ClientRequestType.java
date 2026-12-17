package com.trade.engines.types;

public enum ClientRequestType {
    INVALID,
    NEW,
    CANCEL;

    private static final ClientRequestType[] CACHE = values();

    public static ClientRequestType fromOrdinal(int ordinal) {
        return CACHE[ordinal];
    }
}
