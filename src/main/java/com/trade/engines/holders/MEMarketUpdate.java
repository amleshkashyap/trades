package com.trade.engines.holders;

import com.trade.engines.types.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MEMarketUpdate {
    MarketUpdateType updateType = MarketUpdateType.INVALID;
    OrderId orderId;
    TickerId tickerId;
    Side side = Side.INVALID;
    Price price;
    Qty qty;
    Priority priority;
}
