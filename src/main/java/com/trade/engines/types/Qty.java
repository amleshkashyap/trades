package com.trade.engines.types;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Qty {
    public static final Qty Qty_INVALID = new Qty(Long.MAX_VALUE);

    private long qty;
}
