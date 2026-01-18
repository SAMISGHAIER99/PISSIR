package it.pissir.ingresso.manuale.model;

import java.time.LocalDateTime;

public class IngressoEvent {
    public String deviceId;
    public String ticketId;
    public String targa;
    public String caselloIngresso;
    public String timestamp;

    public IngressoEvent() {}

    public IngressoEvent(String deviceId, String ticketId, String targa, String caselloIngresso, String timestamp) {
        this.deviceId = deviceId;
        this.ticketId = ticketId;
        this.targa = targa;
        this.caselloIngresso = caselloIngresso;
        this.timestamp = timestamp;
    }
}
