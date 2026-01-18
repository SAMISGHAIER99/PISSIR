package it.pissir.ingresso.manuale.device;

import java.util.concurrent.atomic.AtomicInteger;

public class TicketService {
    private final String casello;
    private final AtomicInteger counter = new AtomicInteger(0);

    public TicketService(String casello) {
        this.casello = casello;
    }

    public String generaTicketId() {
        int n = counter.incrementAndGet();
        return casello + "-" + String.format("%06d", n);
    }
}
