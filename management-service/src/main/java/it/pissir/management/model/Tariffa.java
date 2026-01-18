package it.pissir.management.model;

public class Tariffa {

    private int  daCasello;
    private int aCasello;
    private double costo;

    public Tariffa(int daCasello, int aCasello, double costo) {
        this.daCasello = daCasello;
        this.aCasello = aCasello;
        this.costo = costo;
    }

    public int getDaCasello() {
        return daCasello;
    }

    public int getACasello() {
        return aCasello;
    }

    public double getCosto() {
        return costo;
    }
}
