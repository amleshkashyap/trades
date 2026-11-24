package com.trade.engines.types;

import com.trade.engines.holders.MEClientRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.concurrent.ConcurrentLinkedQueue;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientRequestLFQueue {
    private ConcurrentLinkedQueue<MEClientRequest> clientRequests;
}
