package com.trade.engines.holders;

import com.trade.engines.flyweights.ClientResponseFlyweight;
import com.trade.engines.types.*;
import lombok.Getter;
import lombok.Setter;

import java.io.IOException;
import java.lang.foreign.Arena;
import java.util.Objects;

public class MEResponseReader implements Runnable {
    private final ClientResponseLFQueue incomingClientResponse;
    private FileLogger fileLogger;

    @Setter
    @Getter
    volatile boolean run = true;

    public MEResponseReader(ClientResponseLFQueue clientResponseLFQueue) {
        this.incomingClientResponse = clientResponseLFQueue;
        try {
            this.fileLogger = new FileLogger("responseLogs.txt");
        } catch (IOException ex) {
            // pass
        }
    }

    public void processClientResponse(MEClientResponse clientResponse) {
        try (Arena arenaToClose = clientResponse.getArena()) {
            ClientResponseFlyweight reader = new ClientResponseFlyweight();
            reader.wrap(clientResponse.getSegment());
            ClientResponseType cType = reader.getType();
            if (cType == ClientResponseType.FILLED) {
                String msg = getMsg(reader, cType);
                try {
                    this.fileLogger.log(msg);
                } catch (IOException ex) {
                    // pass
                }
                System.out.println(msg);
            }
        }
    }

    private static String getMsg(ClientResponseFlyweight reader, ClientResponseType cType) {
        int clientId = reader.getClientId();
        int tickerId = reader.getTickerId();
        int clientOrderId = reader.getClientOrderId();
        int marketOrderId = reader.getMarketOrderId();
        Side side = reader.getSide();
        int price = reader.getPrice();
        long execQty = reader.getExecQty();
        long leavesQty = reader.getLeavesQty();
        String msg = " * Received a CLIENT RESPONSE: \n    " +
                "  updateType=" + cType +
                ", clientId=" + clientId +
                ", tickerId=" + tickerId +
                ", clientOrderId=" + clientOrderId +
                ", marketOrderId=" + marketOrderId +
                ", side=" + side +
                ", price=" + price +
                ", execQty=" + execQty +
                ", leavesQty=" + leavesQty + "\n";
        return msg;
    }

    @Override
    public void run() {
        try {
            while (run) {
                int idx = this.incomingClientResponse.getClientResponses().getNextReadIndex();
                MEClientResponse clientResponse = this.incomingClientResponse.getClientResponses().getElement(idx);
                if (Objects.nonNull(clientResponse)) {
                    this.processClientResponse(clientResponse);
                    this.incomingClientResponse.getClientResponses().setElement(idx, null);
                    this.incomingClientResponse.getClientResponses().updateReadIndex();
                }
            }
        } catch (Exception e) {
            System.exit(1);
        }
    }
}
