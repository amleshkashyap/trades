package com.trade.engines.holders;

import com.trade.engines.types.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MatchingEngine implements Runnable {
    private OrderBookHashMap tickerOrderBook = new OrderBookHashMap();
    private ClientRequestLFQueue incomingRequests;
    private ClientResponseLFQueue outgoingOgwResponses;
    private MarketUpdateLFQueue outgoingMDUpdates;
    private String timeStr;
    // private Logger logger;
    private volatile boolean run = true;


    public MatchingEngine(
            ClientRequestLFQueue incomingRequests,
            ClientResponseLFQueue outgoingOgwResponses,
            MarketUpdateLFQueue outgoingMDUpdates
    ) {
        this.incomingRequests = incomingRequests;
        this.outgoingOgwResponses = outgoingOgwResponses;
        this.outgoingMDUpdates = outgoingMDUpdates;
        for (int i = 0; i < Constants.ME_MAX_TICKERS; i++) {
            this.tickerOrderBook.set(i, new MEOrderBook(this));
        }
    }

    public void start() {
        run = true;
    }

    public void stop() {
        run = false;
    }

    @Override
    public void run() {
        while(this.run) {
            MEClientRequest clientRequest = this.incomingRequests.getClientRequests().getNextToRead();
            if (Objects.nonNull(clientRequest)) {
                this.processClientRequest(clientRequest);
                this.incomingRequests.getClientRequests().updateReadIndex();
            }
            try {
                Thread.sleep(1000);
                System.out.println("Slept for 1 second In Matching Engine!");
            } catch (InterruptedException ex) {
                // do nothing
                System.out.println(ex.toString());;
            }
        }
    }

    public void processClientRequest(MEClientRequest clientRequest) {
        MEOrderBook orderBook = this.tickerOrderBook.get(clientRequest.getTickerId().getTickerId());
        switch(clientRequest.getCType()) {
            case NEW:
                orderBook.add(
                        clientRequest.getClientId(),
                        clientRequest.getOrderId(),
                        clientRequest.getTickerId(),
                        clientRequest.getSide(),
                        clientRequest.getPrice(),
                        clientRequest.getQty()
                );
                break;

            case CANCEL:
                orderBook.cancel(
                        clientRequest.getClientId(),
                        clientRequest.getOrderId(),
                        clientRequest.getTickerId()
                );
                break;

            default: {
                throw new RuntimeException("Received Invalid Client Request Type");
            }
        }
    }

    public void sendClientResponse(final MEClientResponse clientResponse) {
        this.outgoingOgwResponses.getClientResponses().setNextWriteIndex(clientResponse);
        this.outgoingOgwResponses.getClientResponses().updateWriteIndex();
    }

    public void sendMarketUpdate(final MEMarketUpdate marketUpdate) {
        this.outgoingMDUpdates.getMarketUpdates().setNextWriteIndex(marketUpdate);
        this.outgoingMDUpdates.getMarketUpdates().updateWriteIndex();
    }
}
