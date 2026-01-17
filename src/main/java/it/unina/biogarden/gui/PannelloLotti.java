package it.unina.biogarden.gui;

import it.unina.biogarden.dao.LottoDAO;
import it.unina.biogarden.model.Lotto;
import it.unina.biogarden.model.Utente;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PannelloLotti extends JPanel {

    private Utente utente;
    private JTable table;
    private DefaultTableModel tableModel;

    public PannelloLotti(Utente utente) {
        this.utente = utente;
        setLayout(new BorderLayout());
        setBackground(UIUtils.COL_BG); // Sfondo moderno
        setBorder(new EmptyBorder(30, 30, 30, 30)); // Spaziatura ampia

        // --- HEADER ---
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIUtils.COL_BG);

        JLabel lblTitolo = new JLabel("I Tuoi Lotti");
        lblTitolo.setFont(UIUtils.FONT_TITLE);
        lblTitolo.setForeground(UIUtils.COL_PRIMARY);

        JLabel lblSub = new JLabel("Visualizza e gestisci i tuoi terreni coltivati.");
        lblSub.setFont(UIUtils.FONT_GENERAL);
        lblSub.setForeground(Color.GRAY);

        JPanel titlePanel = new JPanel(new GridLayout(2,1));
        titlePanel.setBackground(UIUtils.COL_BG);
        titlePanel.add(lblTitolo);
        titlePanel.add(lblSub);

        // Bottone Aggiorna in alto a destra
        JButton btnRefresh = UIUtils.createStyledButton("Aggiorna Tabella");
        btnRefresh.addActionListener(e -> caricaDati());

        header.add(titlePanel, BorderLayout.WEST);
        header.add(btnRefresh, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // --- TABELLA ---
        String[] colNames = {"ID", "Nome Lotto", "Posizione", "Dimensione (mq)"};
        // Celle non modificabili
        tableModel = new DefaultTableModel(colNames, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);

        // ---> LA MAGIA DELLO STILE <---
        UIUtils.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        scrollPane.getViewport().setBackground(Color.WHITE);

        // Aggiungiamo un margine tra header e tabella
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(UIUtils.COL_BG);
        tablePanel.setBorder(new EmptyBorder(20, 0, 20, 0));
        tablePanel.add(scrollPane);

        add(tablePanel, BorderLayout.CENTER);

        // --- FOOTER (Bottoni Azioni) ---
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlButtons.setBackground(UIUtils.COL_BG);

        JButton btnNuovo = UIUtils.createStyledButton("+ Aggiungi Nuovo Lotto");
        btnNuovo.setBackground(new Color(255, 152, 0)); // Arancione per distinguere l'azione principale
        btnNuovo.addActionListener(e -> dialogNuovoLotto());

        pnlButtons.add(btnNuovo);
        add(pnlButtons, BorderLayout.SOUTH);

        // Carica i dati all'avvio
        caricaDati();
    }

    private void caricaDati() {
        LottoDAO dao = new LottoDAO();
        List<Lotto> lotti = dao.getLottiDi(utente.getId());

        tableModel.setRowCount(0);
        for (Lotto l : lotti) {
            tableModel.addRow(new Object[]{
                    l.getId(), l.getNome(), l.getPosizione(), l.getDimensione()
            });
        }
    }

    private void dialogNuovoLotto() {
        JTextField txtNome = new JTextField();
        JTextField txtPos = new JTextField();
        JTextField txtDim = new JTextField();

        Object[] message = {
                "Nome Lotto:", txtNome,
                "Posizione:", txtPos,
                "Dimensione (mq):", txtDim
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Nuovo Lotto", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String nome = txtNome.getText();
                String pos = txtPos.getText();
                double dim = Double.parseDouble(txtDim.getText());

                LottoDAO dao = new LottoDAO();
                if(dao.creaLotto(nome, pos, dim, utente.getId())) {
                    JOptionPane.showMessageDialog(this, "Lotto creato con successo!");
                    caricaDati();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Dimensione non valida (usa il punto . per i decimali)");
            }
        }
    }
}