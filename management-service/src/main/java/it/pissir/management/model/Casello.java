package it.pissir.management.model;

public class Casello {

    private int id;
    private String nome;

    public Casello(int id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }
}
