package com.trade.engines.holders;

import com.trade.engines.types.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MEClientRequest {
    ClientRequestType cType = ClientRequestType.INVALID;
    ClientId clientId;
    TickerId tickerId;
    OrderId orderId;
    Side side = Side.INVALID;
    Price price;
    Qty qty;
}
