package com.trade.engines.holders;

import com.trade.engines.types.Price;
import com.trade.engines.types.Side;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MEOrdersAtPrice {
    Side side = Side.INVALID;
    Price price;

    MEOrder firstMeOrder;
    MEOrdersAtPrice prevEntry;
    MEOrdersAtPrice nextEntry;
}
