package it.unina.biogarden.model;

import java.sql.Date;

public class Progetto {
    private int id;
    private String nome;
    private String stagione; // Primavera, Estate, ecc.
    private Date dataInizio;
    private Date dataFine;
    private String descrizione;

    public Progetto(int id, String nome, String stagione, Date dataInizio, Date dataFine, String descrizione) {
        this.id = id;
        this.nome = nome;
        this.stagione = stagione;
        this.dataInizio = dataInizio;
        this.dataFine = dataFine;
        this.descrizione = descrizione;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getStagione() { return stagione; }
    public Date getDataInizio() { return dataInizio; }
    public Date getDataFine() { return dataFine; }
    public String getDescrizione() { return descrizione; }

    @Override
    public String toString() {
        return nome + " (" + stagione + ")";
    }
}