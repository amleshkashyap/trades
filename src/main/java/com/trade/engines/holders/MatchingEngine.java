package com.trade.engines.holders;

import com.trade.engines.types.ClientRequestLFQueue;
import com.trade.engines.types.ClientResponseLFQueue;
import com.trade.engines.types.MarketUpdateLFQueue;
import com.trade.engines.types.OrderBookHashMap;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MatchingEngine {
    OrderBookHashMap ticketOrderBook;
    ClientRequestLFQueue incomingRequests;
    ClientResponseLFQueue outgoingOgwResponses;
    MarketUpdateLFQueue outgoingMDUpdates;
    volatile boolean run = false;
    String timeStr;
    // Logger logger;

    public void start() {

    }

    public void stop() {

    }

    public void run() {

    }

    public void processClientRequest(MEClientRequest clientRequest) {
        // add
        // cancel

    }

    public void sendClientResponse(MEClientResponse clientResponse) {

    }

    public void sendMarketUpdate(final MEMarketUpdate marketUpdate) {

    }
}
