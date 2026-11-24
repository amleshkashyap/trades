package com.trade.engines.holders;

import com.trade.engines.types.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MEOrder {
    TickerId tickerId;
    ClientId clientId;
    OrderId clientOrderId;
    OrderId marketOrderId;
    Side side = Side.INVALID;
    Price price;
    Qty qty;
    Priority priority;

    MEOrder prevOrder;
    MEOrder nextOrder;
}