package it.pissir.management.model;

// ✅ DEVE ESSERE IDENTICA a quella in ingresso-manuale!
public class IngressoEvent {
    public String deviceId;
    public String ticketId;
    public String targa;
    public int caselloId;      // ✅ int invece di String
    public String timestamp;

    public IngressoEvent() {}

    public IngressoEvent(String deviceId, String ticketId, String targa, int caselloId, String timestamp) {
        this.deviceId = deviceId;
        this.ticketId = ticketId;
        this.targa = targa;
        this.caselloId = caselloId;
        this.timestamp = timestamp;
    }
}