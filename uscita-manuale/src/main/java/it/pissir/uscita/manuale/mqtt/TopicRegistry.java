package it.pissir.uscita.manuale.mqtt;

/**
 * Registry dei topic MQTT per USCITA MANUALE
 */
public class TopicRegistry {

    /**
     * Topic per inserimento biglietto da parte dell'utente
     * Esempio: pissir/user/3/insert_ticket
     */
    public static String userInsertTicket(int caselloId) {
        return "pissir/user/" + caselloId + "/insert_ticket";
    }

    /**
     * Topic per richiesta info uscita verso management
     * Esempio: pissir/uscita/manuale/3/request
     */
    public static String uscitaRequest(int caselloId) {
        return "pissir/uscita/manuale/" + caselloId + "/request";
    }

    /**
     * Topic per risposta dal management verso il dispositivo
     * Esempio: pissir/management/response/uscita-manuale-3
     */
    public static String managementResponse(String deviceId) {
        return "pissir/management/response/" + deviceId;
    }

    /**
     * Topic per conferma pagamento
     * Esempio: pissir/uscita/manuale/3/paid
     */
    public static String uscitaPaid(int caselloId) {
        return "pissir/uscita/manuale/" + caselloId + "/paid";
    }
}