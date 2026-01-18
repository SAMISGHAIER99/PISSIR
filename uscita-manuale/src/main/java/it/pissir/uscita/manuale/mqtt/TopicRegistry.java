package it.pissir.uscita.manuale.mqtt;

public final class TopicRegistry {
    private TopicRegistry() {}

    public static String uscitaRequest(String casello) {
        return "pissir/uscita/manuale/" + casello + "/request";
    }

    public static String uscitaPaid(String casello) {
        return "pissir/uscita/manuale/" + casello + "/paid";
    }

    public static String managementResponse(String deviceId) {
        return "pissir/management/response/" + deviceId;
    }

    public static String userInsertTicket(String casello) {
        return "pissir/user/uscita/manuale/" + casello + "/insert_ticket";
    }
}
