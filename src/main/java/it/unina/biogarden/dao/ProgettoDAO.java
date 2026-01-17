package it.unina.biogarden.dao;

import it.unina.biogarden.db.DBConnection;
import it.unina.biogarden.model.Progetto;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ProgettoDAO {

    // 1. Legge TUTTI i progetti dal database
    public List<Progetto> getAllProgetti() {
        List<Progetto> lista = new ArrayList<>();
        String sql = "SELECT * FROM Progetto ORDER BY dataInizio DESC";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                lista.add(new Progetto(
                        rs.getInt("idProgetto"),
                        rs.getString("nome"),
                        rs.getString("stagione"),
                        rs.getDate("dataInizio"),
                        rs.getDate("dataFine"),
                        rs.getString("descrizione")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    // 2. Crea un NUOVO progetto
    public boolean creaProgetto(String nome, String stagione, Date inizio, Date fine, String descrizione) {
        String sql = "INSERT INTO Progetto (nome, stagione, dataInizio, dataFine, descrizione) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, nome);
            pst.setString(2, stagione);
            pst.setDate(3, inizio);
            pst.setDate(4, fine);
            pst.setString(5, descrizione);

            return pst.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}