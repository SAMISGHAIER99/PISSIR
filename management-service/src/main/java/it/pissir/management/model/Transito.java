package it.pissir.management.model;

import java.time.LocalDateTime;

public class Transito {

	public String ticketId;
    private String targa;
    private int caselloIngresso;
    private LocalDateTime ingressoTs;
    private int caselloUscita;
    private LocalDateTime uscitaTs;
   

    private double pedaggio;

    public Transito(String targa, int caselloIngresso, LocalDateTime ingressoTs) {
        this.targa = targa;
        this.caselloIngresso = caselloIngresso;
        this.ingressoTs = ingressoTs;
    }

    public void registraUscita(int caselloUscita, LocalDateTime uscitaTs, double pedaggio) {
        this.caselloUscita = caselloUscita;
        this.uscitaTs = uscitaTs;
        this.pedaggio = pedaggio;
    }

    public String getTarga() {
        return targa;
    }

    public int getCaselloIngresso() {
        return caselloIngresso;
    }

    public LocalDateTime getIngressoTs() {
        return ingressoTs;
    }

    public int getCaselloUscita() {
        return caselloUscita;
    }

    public double getPedaggio() {
        return pedaggio;
    }
}
