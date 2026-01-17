package it.unina.biogarden.model;

public class Utente {
    private int id;
    private String nome;
    private String cognome;
    private String ruolo; // "proprietario" o "coltivatore"

    public Utente(int id, String nome, String cognome, String ruolo) {
        this.id = id;
        this.nome = nome;
        this.cognome = cognome;
        this.ruolo = ruolo;
    }

    public int getId() { return id; }
    public String getNomeCompleto() { return nome + " " + cognome; }
    public String getRuolo() { return ruolo; }

    public boolean isProprietario() {
        return "proprietario".equalsIgnoreCase(ruolo);
    }
}