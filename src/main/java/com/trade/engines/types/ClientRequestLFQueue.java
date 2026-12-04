package com.trade.engines.types;

import com.trade.engines.holders.MEClientRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientRequestLFQueue {
    private LFQueue<MEClientRequest> clientRequests;

    public ClientRequestLFQueue(int numElements) {
        this.clientRequests = new LFQueue<>(numElements);
    }
}
