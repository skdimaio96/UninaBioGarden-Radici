package it.unina.biogarden.dao;

import it.unina.biogarden.db.DBConnection;
import it.unina.biogarden.model.Utente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class BioGardenDAO {

    // ----------------------------------------------------------------
    // 1. METODO DI LOGIN (Già fatto)
    // ----------------------------------------------------------------
    public Utente login(String email, String password) {
        String sql = "SELECT idUtente, nome, cognome, ruolo FROM Utente WHERE email = ? AND password_hash = SHA2(?, 256)";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, email);
            pst.setString(2, password);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return new Utente(
                        rs.getInt("idUtente"),
                        rs.getString("nome"),
                        rs.getString("cognome"),
                        rs.getString("ruolo")
                );
            }
        } catch (Exception e) {
            System.err.println("Errore durante il login: " + e.getMessage());
            e.printStackTrace();
        }
        return null; // Login fallito
    }

    // ----------------------------------------------------------------
    // 2. METODO DI REGISTRAZIONE (Nuovo, aggiunto ora)
    // ----------------------------------------------------------------
    public boolean registraUtente(String nome, String cognome, String email, String password, String ruolo) {
        // La query usa SHA2 per criptare la password direttamente nel DB
        String sql = "INSERT INTO Utente (nome, cognome, email, password_hash, ruolo) VALUES (?, ?, ?, SHA2(?, 256), ?)";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, nome);
            pst.setString(2, cognome);
            pst.setString(3, email);
            pst.setString(4, password);
            pst.setString(5, ruolo); // "proprietario" o "coltivatore"

            int rows = pst.executeUpdate();

            // Se rows > 0 significa che ha inserito 1 riga correttamente
            return rows > 0;

        } catch (SQLIntegrityConstraintViolationException e) {
            // Questo errore scatta se l'email esiste già (UNIQUE constraint nel DB)
            System.err.println("Tentativo di registrazione fallito: L'email " + email + " è già presente.");
            return false;
        } catch (SQLException e) {
            System.err.println("Errore SQL durante la registrazione: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}