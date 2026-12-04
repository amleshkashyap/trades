package com.trade.engines.types;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Priority {
    public static final Priority Priority_INVALID = new Priority(Long.MAX_VALUE);

    private long priority;
}
