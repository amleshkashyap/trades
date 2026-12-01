package com.trade.engines.types;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Price {
    public static final Price Price_INVALID = new Price(Integer.MAX_VALUE);

    private int price;
}
