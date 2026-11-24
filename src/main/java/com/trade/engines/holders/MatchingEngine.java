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
}
