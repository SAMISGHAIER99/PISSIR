package it.pissir.ingresso.telepass.model;

/**
 * Evento di ingresso con Telepass
 * Più semplice del manuale: non c'è ticket_id!
 */
public class IngressoTelepassEvent {
    
    public String deviceId;
    public String telepassId;    // ID del trasmettitore telepass
    public String targa;
    public int caselloId;
    public String timestamp;

    public IngressoTelepassEvent() {}

    public IngressoTelepassEvent(String deviceId, String telepassId, String targa, 
                                 int caselloId, String timestamp) {
        this.deviceId = deviceId;
        this.telepassId = telepassId;
        this.targa = targa;
        this.caselloId = caselloId;
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "IngressoTelepassEvent{" +
                "deviceId='" + deviceId + '\'' +
                ", telepassId='" + telepassId + '\'' +
                ", targa='" + targa + '\'' +
                ", caselloId=" + caselloId +
                ", timestamp='" + timestamp + '\'' +
                '}';
    }
}