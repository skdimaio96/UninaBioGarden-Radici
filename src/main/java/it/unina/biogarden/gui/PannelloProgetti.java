package it.unina.biogarden.gui;

import it.unina.biogarden.dao.ProgettoDAO;
import it.unina.biogarden.model.Progetto;
import it.unina.biogarden.model.Utente;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Date;
import java.util.List;

public class PannelloProgetti extends JPanel {

    private Utente utente;
    private JTable table;
    private DefaultTableModel tableModel;

    public PannelloProgetti(Utente utente) {
        this.utente = utente;
        setLayout(new BorderLayout());
        setBackground(UIUtils.COL_BG);
        setBorder(new EmptyBorder(30, 30, 30, 30));

        // --- HEADER ---
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIUtils.COL_BG);

        JLabel lblTitolo = new JLabel("Progetti Stagionali");
        lblTitolo.setFont(UIUtils.FONT_TITLE);
        lblTitolo.setForeground(UIUtils.COL_PRIMARY);

        JLabel lblSub = new JLabel("💡 Fai doppio click su un progetto per gestire le attività.");
        lblSub.setFont(UIUtils.FONT_GENERAL);
        lblSub.setForeground(new Color(100, 100, 100)); // Grigio scuro

        JPanel titlePanel = new JPanel(new GridLayout(2,1));
        titlePanel.setBackground(UIUtils.COL_BG);
        titlePanel.add(lblTitolo);
        titlePanel.add(lblSub);

        JButton btnRefresh = UIUtils.createStyledButton("Aggiorna");
        btnRefresh.addActionListener(e -> caricaDati());

        header.add(titlePanel, BorderLayout.WEST);
        header.add(btnRefresh, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // --- TABELLA ---
        String[] colNames = {"ID", "Nome Progetto", "Stagione", "Inizio", "Fine", "Descrizione"};
        tableModel = new DefaultTableModel(colNames, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        table = new JTable(tableModel);

        // ---> APPLICAZIONE STILE MODERNO <---
        UIUtils.styleTable(table);

        // EVENTO DOPPIO CLICK (Fondamentale!)
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row != -1) {
                        apriDettaglioProgetto(row);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(UIUtils.COL_BG);
        tablePanel.setBorder(new EmptyBorder(20, 0, 20, 0));
        tablePanel.add(scrollPane);

        add(tablePanel, BorderLayout.CENTER);

        // --- FOOTER ---
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlButtons.setBackground(UIUtils.COL_BG);

        JButton btnNuovo = UIUtils.createStyledButton("+ Nuovo Progetto");
        btnNuovo.setBackground(new Color(255, 152, 0)); // Arancione
        btnNuovo.addActionListener(e -> dialogNuovoProgetto());

        pnlButtons.add(btnNuovo);
        add(pnlButtons, BorderLayout.SOUTH);

        caricaDati();
    }

    private void apriDettaglioProgetto(int row) {
        try {
            int id = (int) tableModel.getValueAt(row, 0);
            String nome = (String) tableModel.getValueAt(row, 1);
            String stag = (String) tableModel.getValueAt(row, 2);
            Date dInizio = (Date) tableModel.getValueAt(row, 3);
            Date dFine = (Date) tableModel.getValueAt(row, 4);
            String desc = (String) tableModel.getValueAt(row, 5);

            Progetto p = new Progetto(id, nome, stag, dInizio, dFine, desc);

            // Apre la finestra di dettaglio
            new DettaglioProgettoFrame(p, utente);

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void caricaDati() {
        ProgettoDAO dao = new ProgettoDAO();
        List<Progetto> lista = dao.getAllProgetti();
        tableModel.setRowCount(0);
        for (Progetto p : lista) {
            tableModel.addRow(new Object[]{
                    p.getId(), p.getNome(), p.getStagione(), p.getDataInizio(), p.getDataFine(), p.getDescrizione()
            });
        }
    }

    private void dialogNuovoProgetto() {
        JTextField txtNome = new JTextField();
        String[] stagioni = {"Primavera", "Estate", "Autunno", "Inverno", "Annuale"};
        JComboBox<String> comboStagione = new JComboBox<>(stagioni);
        JTextField txtInizio = new JTextField("2025-01-01");
        JTextField txtFine = new JTextField("2025-12-31");
        JTextArea txtDesc = new JTextArea(3, 20);

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Nome Progetto:")); panel.add(txtNome);
        panel.add(new JLabel("Stagione:")); panel.add(comboStagione);
        panel.add(new JLabel("Data Inizio (yyyy-mm-dd):")); panel.add(txtInizio);
        panel.add(new JLabel("Data Fine (yyyy-mm-dd):")); panel.add(txtFine);
        panel.add(new JLabel("Descrizione:")); panel.add(new JScrollPane(txtDesc));

        int result = JOptionPane.showConfirmDialog(this, panel, "Crea Nuovo Progetto",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String nome = txtNome.getText();
                String stag = (String) comboStagione.getSelectedItem();
                Date dInizio = Date.valueOf(txtInizio.getText());
                Date dFine = Date.valueOf(txtFine.getText());
                String desc = txtDesc.getText();

                ProgettoDAO dao = new ProgettoDAO();
                if (dao.creaProgetto(nome, stag, dInizio, dFine, desc)) {
                    JOptionPane.showMessageDialog(this, "Progetto creato!");
                    caricaDati();
                }
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, "Data non valida (usa yyyy-mm-dd)", "Errore", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}