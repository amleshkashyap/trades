package com.trade.engines.types;

import com.trade.engines.holders.MEClientRequest;

import java.util.concurrent.ConcurrentLinkedQueue;

public class ClientRequestLFQueue {
    private ConcurrentLinkedQueue<MEClientRequest> clientRequests;
}
