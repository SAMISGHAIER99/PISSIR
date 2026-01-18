package it.pissir.ingresso.manuale.mqtt;

public final class TopicRegistry {
    private TopicRegistry() {}

    public static String ingressoManualeEnter(String casello) {
        return "pissir/ingresso/manuale/" + casello + "/enter";
    }

    // (opzionale) se vuoi ricevere ack dal management
    public static String managementResponse(String deviceId) {
        return "pissir/management/response/" + deviceId;
    }

    // topic “utente->dispositivo” per simulare il pulsante biglietto
    public static String userRequestTicket(String casello) {
        return "pissir/user/ingresso/manuale/" + casello + "/request_ticket";
    }
}
