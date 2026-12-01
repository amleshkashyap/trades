package com.trade.engines.types;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderId {
    public static final OrderId OrderId_INVALID = new OrderId(Integer.MAX_VALUE);

    private int orderId;
}
