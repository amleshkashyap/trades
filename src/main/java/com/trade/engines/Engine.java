package com.trade.engines;

import com.opencsv.CSVReader;
import com.trade.engines.flyweights.ClientRequestFlyweight;
import com.trade.engines.flyweights.ClientResponseFlyweight;
import com.trade.engines.holders.*;
import com.trade.engines.types.*;

import java.io.FileReader;
import java.io.IOException;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.util.ArrayList;
import java.util.Objects;

public class Engine {

    public static void main(String[] args) {
        ClientRequestLFQueue clientRequestLFQueue = new ClientRequestLFQueue(20);
        ClientResponseLFQueue clientResponseLFQueue = new ClientResponseLFQueue(20);
        MarketUpdateLFQueue marketUpdateLFQueue = new MarketUpdateLFQueue(20);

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

        try {
            engineThread.start();
            marketUpdateThread.start();
            responseReaderThread.start();
            System.out.println("Started Matching Engine, Market Update Reader And Response Reader!");
            ArrayList<ClientRequest> requests = buildTestData();
            requests = readFromCsvAndBuildTestData();
            for (int i = 0; i < requests.size(); i++) {
                ClientRequest request = requests.get(i);
                buildAndSendClientRequest(request, clientRequestLFQueue);
                System.out.println("Sent request with OrderId: " + request.getOrderId() + " to RequestLFQueue!");
            }
            try {
                engineThread.join();
                marketUpdateThread.join();
                responseReaderThread.join();
            } catch (InterruptedException ex) {
                System.out.println("Caught an exception while waiting for thread to finish: " + ex.toString());
            }
        } catch (Exception e) {
            engineThread.interrupt();
            marketUpdateThread.interrupt();
            responseReaderThread.interrupt();
            System.exit(1);
        }
    }

    public static void buildAndSendClientRequest(
            ClientRequest clientRequest,
            ClientRequestLFQueue clientRequestLFQueue
    ) {
        Arena arena = Arena.ofShared();
        MemorySegment segment = arena.allocate(ClientResponseFlyweight.byteSize());

        ClientRequestFlyweight response = new ClientRequestFlyweight();

        response.wrap(segment);
        response.setType(clientRequest.getCType());
        response.setClientId(clientRequest.getClientId().getClientId());
        response.setTickerId(clientRequest.getTickerId().getTickerId());
        response.setSide(clientRequest.getSide());
        response.setPrice(clientRequest.getPrice().getPrice());
        response.setQty(clientRequest.getQty().getQty());

        while(true) {
            int idx = clientRequestLFQueue.getClientRequests().getNextWriteIndex();
            if (Objects.isNull(clientRequestLFQueue.getClientRequests().getElement(idx))) {
                clientRequestLFQueue.getClientRequests().setElement(idx, new MEClientRequest(arena, segment));
                clientRequestLFQueue.getClientRequests().updateWriteIndex();
                break;
            }
        }
    }

    public static ArrayList<ClientRequest> readFromCsvAndBuildTestData() {
        String fileName = "testDataLobster.csv";
        ArrayList<ClientRequest> requests = new ArrayList<>();
        try {
            FileReader fileReader = new FileReader(fileName);
            CSVReader csvReader = new CSVReader(fileReader);
            String[] nextRecord;

            int orderId = 0;
            nextRecord = csvReader.readNext();
            boolean c = false;
            while((nextRecord = csvReader.readNext()) != null) {
                orderId += 1;
                c = !c;
                int quantity = Integer.parseInt(nextRecord[3]);
                int price = Integer.parseInt(nextRecord[4]);
                int side = Integer.parseInt(nextRecord[5]);
                requests.add(new ClientRequest(
                        ClientRequestType.NEW,
                        new ClientId((c ? 1 : 2)),
                        new TickerId(1),
                        new OrderId(orderId),
                        side == 1 ? Side.BUY : Side.SELL,
                        new Price(price),
                        new Qty(quantity)
                ));
                if (orderId >= 50000) {
                    break;
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return requests;
    }

    public static ArrayList<ClientRequest> buildTestData() {
        int[][] data = new int[][]{
                {1, 1, 21, 7000, 1},
                {2, 2, 100, 6900, -1},
                {1, 3, 50, 6920, -1},
                {2, 4, 100, 6921, 1},
                {1, 5, 100, 6935, -1},
                {2, 6, 100, 6885, -1},
                {1, 7, 100, 6970, -1},
                {2, 8, 75, 6990, -1},
                {1, 9, 100, 6880, 1},
                {2, 10, 100, 6950, 1},
                {1, 11, 100, 7000, -1},
                {2, 12, 100, 6900, 1},
                {1, 13, 100, 6915, 1},
                {2, 14, 100, 7020, -1},
                {1, 15, 100, 7030, -1},
                {2, 16, 100, 7000, -1},
                {1, 17, 100, 7100, -1},
                {2, 18, 100, 6900, -1},
                {1, 19, 1100, 6985, -1},
                {2, 20, 100, 7000, 1},
                {1, 21, 100, 6995, -1},
                {2, 22, 100, 6800, 1},
                {1, 23, 220, 6700, -1},
                {2, 24, 220, 7200, 1},
                {1, 25, 220, 7000, 1},
                {2, 26, 220, 6980, 1},
        };
        ArrayList<ClientRequest> requests = new ArrayList<>();

        for (int[] datum : data) {
            requests.add(new ClientRequest(
                    ClientRequestType.NEW,
                    new ClientId(datum[0]),
                    new TickerId(1),
                    new OrderId(datum[1]),
                    datum[4] == 1 ? Side.BUY : Side.SELL,
                    new Price(datum[3]),
                    new Qty(datum[2])
            ));
        }
        return requests;
    }
}
