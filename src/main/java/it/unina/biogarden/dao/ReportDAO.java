package it.unina.biogarden.dao;

import it.unina.biogarden.db.DBConnection;
import org.jfree.data.category.DefaultCategoryDataset;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class ReportDAO {

    /**
     * Recupera i dati per il grafico.
     * Usa COALESCE per evitare crash se i numeri sono null.
     */
    public DefaultCategoryDataset getStatisticheRaccolto(int idProprietario) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        String sql = """
            SELECT c.tipo AS Coltura, 
                   COALESCE(SUM(r.quantitaEffettiva), 0) AS Totale,
                   COALESCE(AVG(r.quantitaEffettiva), 0) AS Media,
                   COALESCE(MAX(r.quantitaEffettiva), 0) AS Massima
            FROM Raccolta r
            JOIN Coltura c ON r.idColtura = c.idColtura
            JOIN Lotto l ON c.idLotto = l.idLotto
            WHERE l.idProprietario = ? 
            GROUP BY c.tipo
        """;

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, idProprietario);
            ResultSet rs = pst.executeQuery();

            boolean haDati = false;
            while (rs.next()) {
                haDati = true;
                String coltura = rs.getString("Coltura");
                double totale = rs.getDouble("Totale");
                double media = rs.getDouble("Media");
                double max = rs.getDouble("Massima");

                // Debug: stampa in console per capire se legge i dati
                System.out.println("Trovato per grafico: " + coltura + " -> " + totale);

                dataset.addValue(totale, "Totale Raccolto (kg)", coltura);
                dataset.addValue(media, "Media per Raccolta", coltura);
                dataset.addValue(max, "Picco Massimo", coltura);
            }

            if (!haDati) {
                System.out.println("Nessun dato trovato per utente ID: " + idProprietario);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return dataset;
    }

    /**
     * Genera dati demo e forza l'inserimento immediato dei raccolti
     */
    public boolean generaDatiDemo(int idUtente) {
        try (Connection con = DBConnection.getInstance().getConnection()) {

            // 1. Cerca o Crea Lotto
            int idLotto = 0;
            String checkLotto = "SELECT idLotto FROM Lotto WHERE idProprietario = ? LIMIT 1";
            PreparedStatement pstCheck = con.prepareStatement(checkLotto);
            pstCheck.setInt(1, idUtente);
            ResultSet rs = pstCheck.executeQuery();

            if (rs.next()) {
                idLotto = rs.getInt("idLotto");
            } else {
                String insertLotto = "INSERT INTO Lotto (nome, posizione, dimensione, idProprietario) VALUES ('Lotto Demo', 'Sud', 100, ?)";
                PreparedStatement pstLotto = con.prepareStatement(insertLotto, Statement.RETURN_GENERATED_KEYS);
                pstLotto.setInt(1, idUtente);
                pstLotto.executeUpdate();
                ResultSet keys = pstLotto.getGeneratedKeys();
                if(keys.next()) idLotto = keys.getInt(1);
            }

            if (idLotto == 0) return false;

            // 2. Inserisci Coltura (con tempoMaturazione per il nuovo DB)
            String insertColtura = "INSERT INTO Coltura (tipo, dataSemina, tempoMaturazione, quantitaPianificata, idLotto) VALUES (?, CURDATE(), 90, 100, ?)";

            PreparedStatement pstColt = con.prepareStatement(insertColtura, Statement.RETURN_GENERATED_KEYS);
            pstColt.setString(1, "Zucche Demo");
            pstColt.setInt(2, idLotto);
            pstColt.executeUpdate();

            int idZucche = 0;
            ResultSet rsk = pstColt.getGeneratedKeys();
            if(rsk.next()) idZucche = rsk.getInt(1);

            // 3. Inserisci RACCOLTA (Fondamentale per il grafico!)
            if (idZucche > 0) {
                String insertRaccolta = "INSERT INTO Raccolta (idColtura, quantitaPrevista, quantitaEffettiva, dataEffettiva) VALUES (?, 100, ?, CURDATE())";
                PreparedStatement pstRacc = con.prepareStatement(insertRaccolta);

                pstRacc.setInt(1, idZucche); pstRacc.setDouble(2, 50.0); pstRacc.executeUpdate();
                pstRacc.setInt(1, idZucche); pstRacc.setDouble(2, 75.0); pstRacc.executeUpdate();
                System.out.println("Dati Raccolta Demo inseriti!");
            }

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
