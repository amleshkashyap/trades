package com.trade.engines.types;

import com.trade.engines.holders.MEClientResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.concurrent.ConcurrentLinkedQueue;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientResponseLFQueue {
    private ConcurrentLinkedQueue<MEClientResponse> clientResponses;
}
