package com.trade.engines.holders;

import com.trade.engines.flyweights.MarketUpdateFlyweight;
import com.trade.engines.types.MarketUpdateLFQueue;
import com.trade.engines.types.MarketUpdateType;
import com.trade.engines.types.Side;
import lombok.Getter;
import lombok.Setter;

import java.io.IOException;
import java.lang.foreign.Arena;
import java.util.Objects;

public class MarketUpdateReader implements Runnable {
    private final MarketUpdateLFQueue incomingMarketUpdates;
    private FileLogger fileLogger;

    @Getter
    @Setter
    private volatile boolean run = true;

    public MarketUpdateReader(MarketUpdateLFQueue marketUpdateLFQueue) {
        this.incomingMarketUpdates = marketUpdateLFQueue;
        try {
            this.fileLogger = new FileLogger("marketUpdateLog.txt");
        } catch (IOException ex) {
            // pass
        }
    }

    public void processMarketUpdate(MEMarketUpdate marketUpdate) {
        try (Arena arena = marketUpdate.getArena()) {
            MarketUpdateFlyweight reader = new MarketUpdateFlyweight();
            reader.wrap(marketUpdate.getSegment());
            MarketUpdateType mType = reader.getType();
            if (mType == MarketUpdateType.TRADE) {
                String msg = getMsg(reader, mType);
                try {
                    this.fileLogger.log(msg);
                } catch (IOException e) {
                    // pass
                }
                System.out.println(msg);
            }
        }
    }

    private static String getMsg(MarketUpdateFlyweight reader, MarketUpdateType mType) {
        int orderId = reader.getOrderId();
        int tickerId = reader.getTickerId();
        Side side = reader.getSide();
        int price = reader.getPrice();
        long qty = reader.getQty();
        long priority = reader.getPriority();
        return " * Received a MARKET UPDATE: \n    " +
                "  updateType=" + mType +
                ", orderId=" + orderId +
                ", tickerId=" + tickerId +
                ", side=" + side +
                ", price=" + price +
                ", qty=" + qty +
                ", priority=" + priority + "\n";
    }

    @Override
    public void run() {
        try {
            while (run) {
                int idx = this.incomingMarketUpdates.getMarketUpdates().getNextReadIndex();
                MEMarketUpdate marketUpdate = this.incomingMarketUpdates.getMarketUpdates().getElement(idx);
                if (Objects.nonNull(marketUpdate)) {
                    this.processMarketUpdate(marketUpdate);
                    this.incomingMarketUpdates.getMarketUpdates().setElement(idx, null);
                    this.incomingMarketUpdates.getMarketUpdates().updateReadIndex();
                }
            }
        } catch (Exception e) {
            System.exit(1);
        }
    }
}
