package com.trade.engines.types;

import com.trade.engines.holders.MEClientResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientResponseLFQueue {
    private LFQueue<MEClientResponse> clientResponses;

    public ClientResponseLFQueue(int numElements) {
        this.clientResponses = new LFQueue<>(numElements);
    }
}
