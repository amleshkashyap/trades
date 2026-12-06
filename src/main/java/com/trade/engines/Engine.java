package com.trade.engines;

import com.trade.engines.holders.MEClientRequest;
import com.trade.engines.holders.MEResponseReader;
import com.trade.engines.holders.MarketUpdateReader;
import com.trade.engines.holders.MatchingEngine;
import com.trade.engines.types.*;

import java.util.ArrayList;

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

        MarketUpdateReader marketUpdateReader = new MarketUpdateReader(marketUpdateLFQueue);
        MEResponseReader responseReader = new MEResponseReader(clientResponseLFQueue);

        Thread engineThread = new Thread(matchingEngine);
        Thread marketUpdateThread = new Thread(marketUpdateReader);
        Thread responseReaderThread = new Thread(responseReader);

        engineThread.start();
        marketUpdateThread.start();
        responseReaderThread.start();
        System.out.println("Started Matching Engine, Market Update Reader And Response Reader!");
        ArrayList<MEClientRequest> requests = buildTestData();
        for (int i = 0; i < requests.size(); i++) {
            MEClientRequest request = requests.get(i);
            clientRequestLFQueue.getClientRequests().setNextWriteIndex(request);
            clientRequestLFQueue.getClientRequests().updateWriteIndex();
            System.out.println("Sent request with OrderId: " + request.getOrderId() + " to RequestLFQueue!");
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ex) {
                System.out.println(ex);
            }
        }
        try {
            engineThread.join();
            marketUpdateThread.join();
            responseReaderThread.join();
        } catch (InterruptedException ex) {
            System.out.println("Caught an exception while waiting for thread to finish: " + ex.toString());
        }
    }

    public static ArrayList<MEClientRequest> buildTestData() {
        int[][] data = new int[][]{
                {1, 1, 21, 2238100, 1},
                {1, 2, 100, 2238000, -1},
                {1, 3, 50, 2239900, -1},
                {1, 4, 100, 2240000, -1},
                {1, 5, 100, 2240000, -1},
                {1, 6, 100, 2240000, -1},
                {1, 7, 100, 2239500, -1},
                {1, 8, 75, 2239500 - 1},
                {1, 9, 100, 2238400, 1},
                {1, 10, 100, 2238400, 1},
                {1, 11, 100, 2238600, -1},
                {3, 12, 100, 2238400, 1},
                {1, 13, 100, 2238900, 1},
                {1, 14, 100, 2242000, -1},
                {3, 15, 100, 2242000, -1},
                {1, 16, 100, 2241600, -1},
                {3, 17, 100, 2241600, -1},
                {1, 18, 100, 2241300, -1},
                {1, 19, 1100, 2241000, -1},
                {1, 20, 100, 2241000, -1},
                {3, 21, 100, 2241000, -1},
                {1, 22, 100, 2240800, -1},
                {1, 23, 220, 2240800, -1},
                {3, 24, 220, 2240800, -1},
                {1, 25, 220, 2240800, -1},
                {3, 26, 220, 2240800, -1},
        };
        ArrayList<MEClientRequest> requests = new ArrayList<>();

        for (int[] datum : data) {
            requests.add(new MEClientRequest(
                    ClientRequestType.NEW,
                    new ClientId(1),
                    new TickerId(1),
                    new OrderId(datum[1]),
                    datum[3] == 1 ? Side.BUY : Side.SELL,
                    new Price(datum[2]),
                    new Qty(datum[1])
            ));
        }
        return requests;
    }
}
