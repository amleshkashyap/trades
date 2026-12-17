package com.trade.engines.holders;

import com.trade.engines.flyweights.ClientRequestFlyweight;
import com.trade.engines.flyweights.ClientResponseFlyweight;
import com.trade.engines.types.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.lang.foreign.Arena;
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
        for (int i = 0; i < Constants.ME_MAX_TICKERS + 1; i++) {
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
        try {
            while (this.run) {
                int idx = this.incomingRequests.getClientRequests().getNextReadIndex();
                MEClientRequest clientRequest = this.incomingRequests.getClientRequests().getElement(idx);
                if (Objects.nonNull(clientRequest)) {
                    this.processClientRequest(clientRequest);
                    this.incomingRequests.getClientRequests().setElement(idx, null);
                    this.incomingRequests.getClientRequests().updateReadIndex();
                }
            }
        } catch (Exception e) {
            System.exit(1);
        }
    }

    public void processClientRequest(MEClientRequest clientRequest) {
        try (Arena arenaToDestruct = clientRequest.getArena()) {
            ClientRequestFlyweight reader = new ClientRequestFlyweight();
            reader.wrap(clientRequest.getSegment());
            ClientRequestType cType = reader.getType();
            int clientId = reader.getClientId();
            int orderId = reader.getOrderId();
            int tickerId = reader.getTickerId();
            Side side = reader.getSide();
            int price = reader.getPrice();
            long qty = reader.getQty();
            MEOrderBook orderBook = this.tickerOrderBook.get(tickerId);
            switch (cType) {
                case NEW:
                    orderBook.add(
                            new ClientId(clientId),
                            new OrderId(orderId),
                            new TickerId(tickerId),
                            side,
                            new Price(price),
                            new Qty(qty)
                    );
                    break;

                case CANCEL:
                    orderBook.cancel(
                            new ClientId(clientId),
                            new OrderId(orderId),
                            new TickerId(tickerId)
                    );
                    break;

                default: {
                    throw new RuntimeException("Received Invalid Client Request Type");
                }
            }
        }
    }

    public void sendClientResponse(final MEClientResponse clientResponse) {
        while(true) {
            int idx = this.outgoingOgwResponses.getClientResponses().getNextWriteIndex();
            if (Objects.isNull(this.outgoingOgwResponses.getClientResponses().getElement(idx))) {
                this.outgoingOgwResponses.getClientResponses().setElement(idx, clientResponse);
                this.outgoingOgwResponses.getClientResponses().updateWriteIndex();
                break;
            }
        }
    }

    public void sendMarketUpdate(final MEMarketUpdate marketUpdate) {
        while(true) {
            int idx = this.outgoingMDUpdates.getMarketUpdates().getNextWriteIndex();
            if (Objects.isNull(this.outgoingMDUpdates.getMarketUpdates().getElement(idx))) {
                this.outgoingMDUpdates.getMarketUpdates().setElement(idx, marketUpdate);
                this.outgoingMDUpdates.getMarketUpdates().updateWriteIndex();
                break;
            }
        }
    }
}
