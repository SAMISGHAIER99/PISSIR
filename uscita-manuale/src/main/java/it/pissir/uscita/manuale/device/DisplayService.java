package it.pissir.uscita.manuale.device;

import it.pissir.uscita.manuale.model.UscitaResponse;

public class DisplayService {

    public void mostra(UscitaResponse res) {
        System.out.println("=== USCITA MANUALE ===");
        System.out.println("Ticket: " + res.ticketId);
        System.out.println("Targa: " + res.targa);
        System.out.println("Da: " + res.caselloIngressoId);
        System.out.println("Importo da pagare: € " + res.importo);
        System.out.println("=====================");
    }
}
