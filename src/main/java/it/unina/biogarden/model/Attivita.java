package it.unina.biogarden.model;

import java.sql.Timestamp; // Usa Timestamp perché nel DB è DATETIME

public class Attivita {
    private int id;
    private String tipo;        // semina, irrigazione, raccolta...
    private String descrizione;
    private String stato;       // pianificata, in_corso, completata
    private String priorita;
    private Timestamp dataPianificata;
    private String nomeColtivatore; // Lo recuperiamo con una JOIN per comodità visiva
    private String nomeLotto;       // Idem

    public Attivita(int id, String tipo, String descrizione, String stato, String priorita,
                    Timestamp dataPianificata, String nomeColtivatore, String nomeLotto) {
        this.id = id;
        this.tipo = tipo;
        this.descrizione = descrizione;
        this.stato = stato;
        this.priorita = priorita;
        this.dataPianificata = dataPianificata;
        this.nomeColtivatore = nomeColtivatore;
        this.nomeLotto = nomeLotto;
    }

    // Getters
    public int getId() { return id; }
    public String getTipo() { return tipo; }
    public String getDescrizione() { return descrizione; }
    public String getStato() { return stato; }
    public String getPriorita() { return priorita; }
    public Timestamp getDataPianificata() { return dataPianificata; }
    public String getNomeColtivatore() { return nomeColtivatore; }
    public String getNomeLotto() { return nomeLotto; }
}
