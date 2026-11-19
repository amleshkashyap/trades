package com.trade.engines.types;

import com.trade.engines.holders.MEClientResponse;

import java.util.concurrent.ConcurrentLinkedQueue;

public class ClientResponseLFQueue {
    private ConcurrentLinkedQueue<MEClientResponse> clientResponses;
}
