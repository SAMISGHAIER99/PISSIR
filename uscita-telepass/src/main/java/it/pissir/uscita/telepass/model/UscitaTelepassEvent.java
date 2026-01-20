package it.pissir.uscita.telepass.model;

/**
 * Evento di uscita con Telepass
 * Molto semplice: solo notifica, niente richiesta/pagamento!
 */
public class UscitaTelepassEvent {
    
    public String deviceId;
    public String telepassId;
    public String targa;
    public int caselloId;
    public String timestamp;

    public UscitaTelepassEvent() {}

    public UscitaTelepassEvent(String deviceId, String telepassId, String targa, 
                               int caselloId, String timestamp) {
        this.deviceId = deviceId;
        this.telepassId = telepassId;
        this.targa = targa;
        this.caselloId = caselloId;
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "UscitaTelepassEvent{" +
                "deviceId='" + deviceId + '\'' +
                ", telepassId='" + telepassId + '\'' +
                ", targa='" + targa + '\'' +
                ", caselloId=" + caselloId +
                ", timestamp='" + timestamp + '\'' +
                '}';
    }
}