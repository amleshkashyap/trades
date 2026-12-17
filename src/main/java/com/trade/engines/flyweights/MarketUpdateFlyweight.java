package com.trade.engines.flyweights;

import com.trade.engines.types.*;

import java.lang.foreign.*;

public class MarketUpdateFlyweight {
    private static final StructLayout LAYOUT = MemoryLayout.structLayout(
            ValueLayout.JAVA_LONG.withName("qty"),
            ValueLayout.JAVA_LONG.withName("priority"),
            ValueLayout.JAVA_INT.withName("updateType"),
            ValueLayout.JAVA_INT.withName("orderId"),
            ValueLayout.JAVA_INT.withName("tickerId"),
            ValueLayout.JAVA_INT.withName("side"),
            ValueLayout.JAVA_INT.withName("price")
    );

    private static final long OFFSET_TYPE = LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("updateType"));
    private static final long OFFSET_ID = LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("orderId"));
    private static final long OFFSET_TICKER = LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("tickerId"));
    private static final long OFFSET_SIDE = LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("side"));
    private static final long OFFSET_PRICE = LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("price"));
    private static final long OFFSET_QTY = LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("qty"));
    private static final long OFFSET_PRIORITY = LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("priority"));

    private MemorySegment segment;

    public static long byteSize() {
        return LAYOUT.byteSize();
    }

    public MarketUpdateFlyweight wrap(MemorySegment segment) {
        this.segment = segment;
        return this;
    }

    public MarketUpdateType getType() {
        return MarketUpdateType.fromOrdinal(segment.get(ValueLayout.JAVA_INT, OFFSET_TYPE));
    }

    public void setType(MarketUpdateType type) {
        segment.set(ValueLayout.JAVA_INT, OFFSET_TYPE, type.ordinal());
    }

    public int getOrderId() {
        return segment.get(ValueLayout.JAVA_INT, OFFSET_ID);
    }

    public void setOrderId(int orderId) {
        segment.set(ValueLayout.JAVA_INT, OFFSET_ID, orderId);
    }

    public int getTickerId() {
        return segment.get(ValueLayout.JAVA_INT, OFFSET_TICKER);
    }

    public void setTickerId(int tickerId) {
        segment.set(ValueLayout.JAVA_INT, OFFSET_TICKER, tickerId);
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

    public long getQty() {
        return segment.get(ValueLayout.JAVA_LONG, OFFSET_QTY);
    }

    public void setQty(long qty) {
        segment.set(ValueLayout.JAVA_LONG, OFFSET_QTY, qty);
    }

    public long getPriority() {
        return segment.get(ValueLayout.JAVA_LONG, OFFSET_PRIORITY);
    }

    public void setPriority(long priority) {
        segment.set(ValueLayout.JAVA_LONG, OFFSET_PRIORITY, priority);
    }
}
