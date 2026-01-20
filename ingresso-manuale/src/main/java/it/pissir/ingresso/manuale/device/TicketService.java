package it.pissir.ingresso.manuale.device;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Servizio per generare ID ticket univoci
 * Formato: CASELLOID-TICKET-NUMERO
 * Esempio: 1-TICKET-001, 3-TICKET-042
 */
public class TicketService {

    private final int caselloId;
    private final AtomicInteger counter = new AtomicInteger(0);

    public TicketService(int caselloId) {
        this.caselloId = caselloId;
    }

    /**
     * Genera un ticket ID univoco
     * Formato: {caselloId}-TICKET-{numero progressivo}
     */
    public String generaTicketId() {
        int num = counter.incrementAndGet();
        return String.format("%d-TICKET-%03d", caselloId, num);
    }
}