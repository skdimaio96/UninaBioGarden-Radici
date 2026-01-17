package it.unina.biogarden.dao;

import it.unina.biogarden.db.DBConnection;
import it.unina.biogarden.model.Attivita;
import it.unina.biogarden.model.Utente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AttivitaDAO {

    // 1. Recupera attività con JOIN per mostrare nomi invece di numeri
    public List<Attivita> getAttivitaByProgetto(int idProgetto) {
        List<Attivita> lista = new ArrayList<>();
        String sql = """
            SELECT a.*, u.cognome AS cognomeColt, l.nome AS nomeLotto
            FROM Attivita a
            JOIN Utente u ON a.idColtivatore = u.idUtente
            JOIN Lotto l ON a.idLotto = l.idLotto
            WHERE a.idProgetto = ?
            ORDER BY a.dataPianificata ASC
        """;

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, idProgetto);
            ResultSet rs = pst.executeQuery();

            while(rs.next()) {
                lista.add(new Attivita(
                        rs.getInt("idAttivita"),
                        rs.getString("tipo"),
                        rs.getString("descrizione"),
                        rs.getString("stato"),
                        rs.getString("priorita"),
                        rs.getTimestamp("dataPianificata"),
                        rs.getString("cognomeColt"),
                        rs.getString("nomeLotto")
                ));
            }
        } catch(Exception e) { e.printStackTrace(); }
        return lista;
    }

    // 2. Aggiorna lo stato (es. click tasto destro -> Completata)
    public boolean aggiornaStato(int idAttivita, String nuovoStato) {
        String sql = "UPDATE Attivita SET stato = ? WHERE idAttivita = ?";
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, nuovoStato);
            pst.setInt(2, idAttivita);
            return pst.executeUpdate() > 0;
        } catch(Exception e) { return false; }
    }

    // 3. Crea nuova attività
    public boolean creaAttivita(String tipo, String desc, String priorita, String data,
                                int idColtivatore, int idLotto, int idProgetto) {
        String sql = "INSERT INTO Attivita (tipo, descrizione, priorita, dataPianificata, idColtivatore, idLotto, idProgetto) VALUES (?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, tipo);
            pst.setString(2, desc);
            pst.setString(3, priorita);
            pst.setString(4, data); // Passiamo stringa "yyyy-MM-dd HH:mm"
            pst.setInt(5, idColtivatore);
            pst.setInt(6, idLotto);
            pst.setInt(7, idProgetto);

            return pst.executeUpdate() > 0;
        } catch(Exception e) { e.printStackTrace(); return false; }
    }

    // Helper: Lista dei coltivatori per la ComboBox
    public List<Utente> getColtivatoriDisponibili() {
        List<Utente> lista = new ArrayList<>();
        String sql = "SELECT * FROM Utente WHERE ruolo = 'coltivatore'";
        try (Connection con = DBConnection.getInstance().getConnection();
             ResultSet rs = con.createStatement().executeQuery(sql)) {
            while(rs.next()) {
                lista.add(new Utente(rs.getInt("idUtente"), rs.getString("nome"), rs.getString("cognome"), "coltivatore"));
            }
        } catch(Exception e) { e.printStackTrace(); }
        return lista;
    }
}
