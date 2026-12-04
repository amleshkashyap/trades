package com.trade.engines;

import com.trade.engines.holders.MatchingEngine;
import com.trade.engines.types.ClientRequestLFQueue;
import com.trade.engines.types.ClientResponseLFQueue;
import com.trade.engines.types.MarketUpdateLFQueue;

public class Engine {

    public static void main(String[] args) {
        ClientRequestLFQueue clientRequestLFQueue = new ClientRequestLFQueue(2000);
        ClientResponseLFQueue clientResponseLFQueue = new ClientResponseLFQueue(2000);
        MarketUpdateLFQueue marketUpdateLFQueue = new MarketUpdateLFQueue(2000);

        MatchingEngine matchingEngine = new MatchingEngine(
                clientRequestLFQueue,
                clientResponseLFQueue,
                marketUpdateLFQueue
        );

        Thread engineThread = new Thread(matchingEngine);
        engineThread.start();
        System.out.println("Started Matching Engine");
        try {
            engineThread.join();
        } catch (InterruptedException ex) {
            System.out.println("Caught an exception while waiting for thread to finish: " + ex.toString());
        }
    }
}
