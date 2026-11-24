package com.trade.engines.holders;

import com.trade.engines.types.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MEClientResponse {
    ClientResponseType clientResponseType = ClientResponseType.INVALID;
    ClientId clientId;
    TickerId tickerId;
    OrderId clientOrderId;
    OrderId marketOrderId;
    Side side = Side.INVALID;
    Price price;
    Qty execQty;
    Qty leavesQty;
}
