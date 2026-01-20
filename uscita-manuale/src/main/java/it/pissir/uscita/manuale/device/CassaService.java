package it.pissir.uscita.manuale.device;

/**
 * Servizio che simula la cassa per il pagamento
 * VERSIONE SIMULATA: paga automaticamente dopo 2 secondi
 */
public class CassaService {

    /**
     * Simula l'inserimento di denaro da parte del guidatore
     * @param importoRichiesto l'importo da pagare
     * @return l'importo effettivamente pagato
     */
    public double riceviPagamento(double importoRichiesto) {
        
        System.out.println("[CASSA] 💰 Importo richiesto: €" + importoRichiesto);
        System.out.println("[CASSA] ⏳ Attendo inserimento denaro...");
        
        try {
            // Simula il tempo di inserimento denaro (2 secondi)
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // Simula pagamento esatto
        double importoPagato = importoRichiesto;
        
        System.out.println("[CASSA] ✅ Pagamento ricevuto: €" + importoPagato);
        
        return importoPagato;
    }
    
    /**
     * VERSIONE ALTERNATIVA: con input da console
     * Decommentala se vuoi testare manualmente
     */
    /*
    public double riceviPagamentoManuale(double importoRichiesto) {
        System.out.println("[CASSA] 💰 Importo da pagare: €" + importoRichiesto);
        System.out.print("[CASSA] Inserisci denaro (premi INVIO quando fatto): ");
        
        try {
            new java.util.Scanner(System.in).nextLine();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        System.out.println("[CASSA] ✅ Pagamento accettato!");
        return importoRichiesto;
    }
    */
}