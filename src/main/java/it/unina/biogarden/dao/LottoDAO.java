package it.unina.biogarden.dao;

import it.unina.biogarden.db.DBConnection;
import it.unina.biogarden.model.Lotto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class LottoDAO {

    // Recupera tutti i lotti di uno specifico proprietario
    public List<Lotto> getLottiDi(int idProprietario) {
        List<Lotto> lista = new ArrayList<>();
        String sql = "SELECT * FROM Lotto WHERE idProprietario = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, idProprietario);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                Lotto l = new Lotto(
                        rs.getInt("idLotto"),
                        rs.getString("nome"),
                        rs.getString("posizione"),
                        rs.getDouble("dimensione"),
                        rs.getInt("idProprietario")
                );
                lista.add(l);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    // Metodo per creare un NUOVO lotto (opzionale ma utile)
    public boolean creaLotto(String nome, String posizione, double dimensione, int idProprietario) {
        String sql = "INSERT INTO Lotto (nome, posizione, dimensione, idProprietario) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, nome);
            pst.setString(2, posizione);
            pst.setDouble(3, dimensione);
            pst.setInt(4, idProprietario);

            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}