package com.trade.engines.types;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderId {
    public static final long OrderId_INVALID = Long.MAX_VALUE;

    private long orderId;
}
