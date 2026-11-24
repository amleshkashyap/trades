package com.trade.engines.types;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TickerId {
    public static final long TickerId_INVALID = Long.MAX_VALUE;

    private long tickerId;
}
