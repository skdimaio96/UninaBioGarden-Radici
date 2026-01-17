package it.unina.biogarden.dao;

import it.unina.biogarden.db.DBConnection;
import it.unina.biogarden.model.Attivita;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class NotificaDAO {

    /**
     * Trova tutte le attività non completate che scadono nei prossimi 3 giorni (o sono già scadute).
     * Filtra in base al ruolo:
     * - Se sei COLTIVATORE: Vedi solo le tue scadenze.
     * - Se sei PROPRIETARIO: Vedi le scadenze di TUTTI (controllo globale).
     */
    public List<String> getScadenzeImminenti(int idUtente, String ruolo) {
        List<String> messaggi = new ArrayList<>();

        String sql;
        if (ruolo.equalsIgnoreCase("coltivatore")) {
            // Il coltivatore vede solo le sue
            sql = """
                SELECT a.descrizione, a.dataPianificata, p.nome AS nomeProgetto, l.nome AS nomeLotto
                FROM Attivita a
                JOIN Progetto p ON a.idProgetto = p.idProgetto
                JOIN Lotto l ON a.idLotto = l.idLotto
                WHERE a.idColtivatore = ? 
                  AND a.stato != 'completata'
                  AND a.dataPianificata <= DATE_ADD(CURDATE(), INTERVAL 3 DAY)
                ORDER BY a.dataPianificata ASC
            """;
        } else {
            // Il proprietario vede TUTTO ciò che scade nei suoi lotti
            sql = """
                SELECT a.descrizione, a.dataPianificata, p.nome AS nomeProgetto, l.nome AS nomeLotto, u.cognome
                FROM Attivita a
                JOIN Progetto p ON a.idProgetto = p.idProgetto
                JOIN Lotto l ON a.idLotto = l.idLotto
                JOIN Utente u ON a.idColtivatore = u.idUtente
                WHERE l.idProprietario = ? 
                  AND a.stato != 'completata'
                  AND a.dataPianificata <= DATE_ADD(CURDATE(), INTERVAL 3 DAY)
                ORDER BY a.dataPianificata ASC
            """;
        }

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, idUtente);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                String data = rs.getString("dataPianificata").substring(0, 16); // Taglia i secondi
                String desc = rs.getString("descrizione");
                String prog = rs.getString("nomeProgetto");

                String msg;
                if(ruolo.equalsIgnoreCase("proprietario")) {
                    String chi = rs.getString("cognome");
                    msg = "⚠️ URGENTE: " + chi + " deve fare '" + desc + "' nel progetto " + prog + " entro il " + data;
                } else {
                    msg = "⏰ RICORDATI: Devi fare '" + desc + "' (" + prog + ") entro il " + data;
                }
                messaggi.add(msg);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        if (messaggi.isEmpty()) {
            messaggi.add("✅ Nessuna scadenza imminente. Rilassati!");
        }

        return messaggi;
    }
}