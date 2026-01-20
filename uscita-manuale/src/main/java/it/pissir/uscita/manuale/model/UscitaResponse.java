package it.pissir.uscita.manuale.model;

/**
 * Risposta dal management al dispositivo di uscita
 */
public class UscitaResponse {
    
    public String ticketId;
    public String targa;
    public int caselloIngressoId;    // ✅ ID invece di nome
    public String timestampIngresso;
    public double importo;

    public UscitaResponse() {}

    public UscitaResponse(String ticketId, String targa, int caselloIngressoId, 
                          String timestampIngresso, double importo) {
        this.ticketId = ticketId;
        this.targa = targa;
        this.caselloIngressoId = caselloIngressoId;
        this.timestampIngresso = timestampIngresso;
        this.importo = importo;
    }

    @Override
    public String toString() {
        return "UscitaResponse{" +
                "ticketId='" + ticketId + '\'' +
                ", targa='" + targa + '\'' +
                ", caselloIngressoId=" + caselloIngressoId +
                ", timestampIngresso='" + timestampIngresso + '\'' +
                ", importo=" + importo +
                '}';
    }
}