package com.trade.engines.types;

import com.trade.engines.holders.MEMarketUpdate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MarketUpdateLFQueue {
    private LFQueue<MEMarketUpdate> marketUpdates;

    public MarketUpdateLFQueue(int numElements) {
        this.marketUpdates = new LFQueue<>(numElements);
    }
}
