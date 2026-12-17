package com.trade.engines.flyweights;

import com.trade.engines.types.*;

import java.lang.foreign.*;

public class ClientResponseFlyweight {
    private static final StructLayout LAYOUT = MemoryLayout.structLayout(
            ValueLayout.JAVA_LONG.withName("execQty"),
            ValueLayout.JAVA_LONG.withName("leavesQty"),
            ValueLayout.JAVA_INT.withName("cType"),
            ValueLayout.JAVA_INT.withName("clientId"),
            ValueLayout.JAVA_INT.withName("tickerId"),
            ValueLayout.JAVA_INT.withName("clientOrderId"),
            ValueLayout.JAVA_INT.withName("marketOrderId"),
            ValueLayout.JAVA_INT.withName("side"),
            ValueLayout.JAVA_INT.withName("price")
    );

    private static final long OFFSET_TYPE = LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("cType"));
    private static final long OFFSET_CLIENT = LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("clientId"));
    private static final long OFFSET_TICKER = LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("tickerId"));
    private static final long OFFSET_ID = LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("clientOrderId"));
    private static final long OFFSET_MARKET = LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("marketOrderId"));
    private static final long OFFSET_SIDE = LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("side"));
    private static final long OFFSET_PRICE = LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("price"));
    private static final long OFFSET_EXEC = LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("execQty"));
    private static final long OFFSET_LEAVES = LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("leavesQty"));

    private MemorySegment segment;

    public static long byteSize() {
        return LAYOUT.byteSize();
    }

    public ClientResponseFlyweight wrap(MemorySegment segment) {
        this.segment = segment;
        return this;
    }

    public ClientResponseType getType() {
        return ClientResponseType.fromOrdinal(segment.get(ValueLayout.JAVA_INT, OFFSET_TYPE));
    }

    public void setType(ClientResponseType type) {
        segment.set(ValueLayout.JAVA_INT, OFFSET_TYPE, type.ordinal());
    }

    public int getClientId() {
        return segment.get(ValueLayout.JAVA_INT, OFFSET_CLIENT);
    }

    public void setClientId(int clientId) {
        segment.set(ValueLayout.JAVA_INT, OFFSET_CLIENT, clientId);
    }

    public int getTickerId() {
        return segment.get(ValueLayout.JAVA_INT, OFFSET_TICKER);
    }

    public void setTickerId(int tickerId) {
        segment.set(ValueLayout.JAVA_INT, OFFSET_TICKER, tickerId);
    }

    public int getClientOrderId() {
        return segment.get(ValueLayout.JAVA_INT, OFFSET_ID);
    }

    public void setClientOrderId(int clientOrderId) {
        segment.set(ValueLayout.JAVA_INT, OFFSET_ID, clientOrderId);
    }

    public int getMarketOrderId() {
        return segment.get(ValueLayout.JAVA_INT, OFFSET_MARKET);
    }

    public void setMarketOrderId(int marketOrderId) {
        segment.set(ValueLayout.JAVA_INT, OFFSET_MARKET, marketOrderId);
    }

    public Side getSide() {
        return Side.fromOrdinal(segment.get(ValueLayout.JAVA_INT, OFFSET_SIDE));
    }

    public void setSide(Side side) {
        segment.set(ValueLayout.JAVA_INT, OFFSET_SIDE, side.ordinal());
    }

    public int getPrice() {
        return segment.get(ValueLayout.JAVA_INT, OFFSET_PRICE);
    }

    public void setPrice(int price) {
        segment.set(ValueLayout.JAVA_INT, OFFSET_PRICE, price);
    }

    public long getExecQty() {
        return segment.get(ValueLayout.JAVA_LONG, OFFSET_EXEC);
    }

    public void setExecQty(long execQty) {
        segment.set(ValueLayout.JAVA_LONG, OFFSET_EXEC, execQty);
    }

    public long getLeavesQty() {
        return segment.get(ValueLayout.JAVA_LONG, OFFSET_LEAVES);
    }

    public void setLeavesQty(long leavesQty) {
        segment.set(ValueLayout.JAVA_LONG, OFFSET_LEAVES, leavesQty);
    }
}
