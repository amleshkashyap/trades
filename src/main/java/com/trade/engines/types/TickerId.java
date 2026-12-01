package com.trade.engines.types;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TickerId {
    public static final int TickerId_INVALID = Integer.MAX_VALUE;

    private int tickerId;
}
