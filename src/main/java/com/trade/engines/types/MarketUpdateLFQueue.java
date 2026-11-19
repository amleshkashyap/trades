package com.trade.engines.types;

import com.trade.engines.holders.MEMarketUpdate;

import java.util.concurrent.ConcurrentLinkedQueue;

public class MarketUpdateLFQueue {
    private ConcurrentLinkedQueue<MEMarketUpdate> marketUpdates;
}
