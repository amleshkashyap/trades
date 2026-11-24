package com.trade.engines.types;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientId {
    public static final long ClientId_INVALID = Long.MAX_VALUE;
    private long clientId;
}
