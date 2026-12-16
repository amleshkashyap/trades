package com.trade.engines.holders;

import com.trade.engines.types.MarketUpdateLFQueue;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

public class MarketUpdateReader implements Runnable {
    private final MarketUpdateLFQueue incomingMarketUpdates;

    @Getter
    @Setter
    private volatile boolean run = true;

    public MarketUpdateReader(MarketUpdateLFQueue marketUpdateLFQueue) {
        this.incomingMarketUpdates = marketUpdateLFQueue;
    }

    public void processMarketUpdate(MEMarketUpdate marketUpdate) {
        System.out.println(" ** Received a MARKET UPDATE: \n    " + marketUpdate.toString() + "\n");    }

    @Override
    public void run() {
        while(run) {
            MEMarketUpdate marketUpdate = this.incomingMarketUpdates.getMarketUpdates().getNextToRead();
            if (Objects.nonNull(marketUpdate)) {
                this.processMarketUpdate(marketUpdate);
                this.incomingMarketUpdates.getMarketUpdates().updateReadIndex();
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException ex) {
                // do nothing
                System.out.println(ex.toString());;
            }
        }
    }
}
