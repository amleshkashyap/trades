package com.trade.engines.types;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientId {
    public static final ClientId ClientId_INVALID = new ClientId(Integer.MAX_VALUE);
    private int clientId;
}
