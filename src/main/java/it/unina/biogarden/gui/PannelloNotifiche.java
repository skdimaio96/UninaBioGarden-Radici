package it.unina.biogarden.gui;

import it.unina.biogarden.dao.NotificaDAO;
import it.unina.biogarden.model.Utente;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.util.List;

public class PannelloNotifiche extends JPanel {

    private Utente utente;
    private JPanel listContainer;

    public PannelloNotifiche(Utente utente) {
        this.utente = utente;
        setLayout(new BorderLayout());
        setBackground(UIUtils.COL_BG); // Sfondo generale chiaro
        setBorder(new EmptyBorder(30, 30, 30, 30)); // Margine esterno grande

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIUtils.COL_BG);
        JLabel lblTitolo = new JLabel("Centro Notifiche");
        lblTitolo.setFont(UIUtils.FONT_TITLE);
        lblTitolo.setForeground(UIUtils.COL_PRIMARY);

        JButton btnRefresh = UIUtils.createStyledButton("Aggiorna");
        btnRefresh.addActionListener(e -> caricaNotifiche());

        header.add(lblTitolo, BorderLayout.WEST);
        header.add(btnRefresh, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // LISTA SCROLLABILE
        listContainer = new JPanel();
        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
        listContainer.setBackground(UIUtils.COL_BG); // Importante: stesso colore sfondo

        JScrollPane scroll = new JScrollPane(listContainer);
        scroll.setBorder(null); // Via i bordi brutti dello scroll
        scroll.getViewport().setBackground(UIUtils.COL_BG);
        // Aumenta velocità scroll
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(scroll, BorderLayout.CENTER);

        caricaNotifiche();
    }

    private void caricaNotifiche() {
        listContainer.removeAll();
        listContainer.add(Box.createVerticalStrut(20)); // Spazio in cima

        NotificaDAO dao = new NotificaDAO();
        List<String> notifiche = dao.getScadenzeImminenti(utente.getId(), utente.getRuolo());

        for (String testo : notifiche) {
            // CARD DESIGN
            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(Color.WHITE);
            card.setMaximumSize(new Dimension(900, 80)); // Larghezza max, altezza fissa
            card.setPreferredSize(new Dimension(900, 80));

            // Bordo sinistro colorato (Verde o Rosso) + Ombra leggera sotto
            boolean isUrgent = testo.contains("URGENTE") || testo.contains("RICORDATI");
            Color accentColor = isUrgent ? new Color(220, 53, 69) : UIUtils.COL_PRIMARY; // Rosso o Verde

            card.setBorder(BorderFactory.createCompoundBorder(
                    new MatteBorder(0, 0, 1, 0, new Color(230,230,230)), // Linea sotto
                    new MatteBorder(0, 5, 0, 0, accentColor) // Linea colorata a sinistra
            ));

            // ICONA
            JLabel lblIcon = new JLabel(isUrgent ? "🔥" : "📅");
            lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
            lblIcon.setBorder(new EmptyBorder(0, 20, 0, 15)); // Padding icona

            // TESTO
            // Usiamo HTML per formattare grassetto automaticamente
            String htmlText = "<html><body style='width: 600px'>";
            if(isUrgent) htmlText += "<b>SCADENZA IMMINENTE</b><br>";
            htmlText += testo.replace("URGENTE:", "").replace("RICORDATI:", ""); // Puliamo il testo raw
            htmlText += "</body></html>";

            JLabel lblText = new JLabel(htmlText);
            lblText.setFont(UIUtils.FONT_GENERAL);
            lblText.setForeground(UIUtils.COL_TEXT);

            card.add(lblIcon, BorderLayout.WEST);
            card.add(lblText, BorderLayout.CENTER);

            // Aggiungiamo la card alla lista + spazio vuoto
            listContainer.add(card);
            listContainer.add(Box.createVerticalStrut(10)); // Spazio tra le card
        }

        listContainer.revalidate();
        listContainer.repaint();
    }
}
