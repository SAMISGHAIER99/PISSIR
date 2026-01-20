package it.pissir.uscita.manuale.model;

/**
 * Richiesta di uscita dal dispositivo verso management
 */
public class UscitaRequest {
    
    public String deviceId;
    public String ticketId;
    public int caselloUscitaId;  // ✅ USA ID invece di nome
    public String timestamp;

    public UscitaRequest() {}

    public UscitaRequest(String deviceId, String ticketId, int caselloUscitaId, String timestamp) {
        this.deviceId = deviceId;
        this.ticketId = ticketId;
        this.caselloUscitaId = caselloUscitaId;
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "UscitaRequest{" +
                "deviceId='" + deviceId + '\'' +
                ", ticketId='" + ticketId + '\'' +
                ", caselloUscitaId=" + caselloUscitaId +
                ", timestamp='" + timestamp + '\'' +
                '}';
    }
}