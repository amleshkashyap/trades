package com.trade.engines.types;

import com.trade.engines.holders.MEMarketUpdate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.concurrent.ConcurrentLinkedQueue;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MarketUpdateLFQueue {
    private ConcurrentLinkedQueue<MEMarketUpdate> marketUpdates;
}
