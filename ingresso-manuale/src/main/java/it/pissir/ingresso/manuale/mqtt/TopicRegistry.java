package it.pissir.ingresso.manuale.mqtt;

/**
 * Registry dei topic MQTT per INGRESSO MANUALE
 */
public class TopicRegistry {

    /**
     * Topic per richiesta biglietto da parte dell'utente
     * Esempio: pissir/user/1/request_ticket
     */
    public static String userRequestTicket(int caselloId) {
        return "pissir/user/" + caselloId + "/request_ticket";
    }

    /**
     * Topic per notifica ingresso verso management
     * Esempio: pissir/ingresso/manuale/1/enter
     */
    public static String ingressoManualeEnter(int caselloId) {
        return "pissir/ingresso/manuale/" + caselloId + "/enter";
    }
}