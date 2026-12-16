package com.trade.engines.holders;

import com.trade.engines.types.ClientResponseLFQueue;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

public class MEResponseReader implements Runnable {
    private final ClientResponseLFQueue incomingClientResponse;

    @Setter
    @Getter
    volatile boolean run = true;

    public MEResponseReader(ClientResponseLFQueue clientResponseLFQueue) {
        this.incomingClientResponse = clientResponseLFQueue;
    }

    public void processClientResponse(MEClientResponse clientResponse) {
        System.out.println(" * Received a CLIENT RESPONSE: \n    " + clientResponse.toString() + "\n");
    }

    @Override
    public void run() {
        while(run) {
            MEClientResponse clientResponse = this.incomingClientResponse.getClientResponses().getNextToRead();
            if (Objects.nonNull(clientResponse)) {
                this.processClientResponse(clientResponse);
                this.incomingClientResponse.getClientResponses().updateReadIndex();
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
