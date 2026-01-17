package it.unina.biogarden.model;

public class Lotto {
    private int id;
    private String nome;
    private String posizione;
    private double dimensione;
    private int idProprietario;

    public Lotto(int id, String nome, String posizione, double dimensione, int idProprietario) {
        this.id = id;
        this.nome = nome;
        this.posizione = posizione;
        this.dimensione = dimensione;
        this.idProprietario = idProprietario;
    }

    // Getters
    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getPosizione() { return posizione; }
    public double getDimensione() { return dimensione; }
    public int getIdProprietario() { return idProprietario; }

    // Utile per mostrarlo nelle combobox future
    @Override
    public String toString() {
        return nome + " (" + dimensione + " mq)";
    }
}