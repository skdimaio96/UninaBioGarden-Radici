package it.unina.biogarden.gui;

import it.unina.biogarden.dao.AttivitaDAO;
import it.unina.biogarden.dao.LottoDAO;
import it.unina.biogarden.model.Attivita;
import it.unina.biogarden.model.Lotto;
import it.unina.biogarden.model.Progetto;
import it.unina.biogarden.model.Utente;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DettaglioProgettoFrame extends JFrame {

    private Progetto progetto;
    private Utente proprietario;
    private JTable table;
    private DefaultTableModel tableModel;

    public DettaglioProgettoFrame(Progetto progetto, Utente proprietario) {
        super("Gestione Attività - " + progetto.getNome());
        this.progetto = progetto;
        this.proprietario = proprietario;

        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Layout principale con sfondo UIUtils
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UIUtils.COL_BG);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        setContentPane(mainPanel);

        // --- HEADER ---
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIUtils.COL_BG);

        JLabel lblTitle = new JLabel("Attività: " + progetto.getNome());
        lblTitle.setFont(UIUtils.FONT_TITLE);
        lblTitle.setForeground(UIUtils.COL_PRIMARY);

        JLabel lblSub = new JLabel("Stagione: " + progetto.getStagione() + " | Tasto destro per cambiare stato.");
        lblSub.setFont(UIUtils.FONT_GENERAL);
        lblSub.setForeground(Color.GRAY);

        JPanel titleBox = new JPanel(new GridLayout(2,1));
        titleBox.setBackground(UIUtils.COL_BG);
        titleBox.add(lblTitle);
        titleBox.add(lblSub);

        header.add(titleBox, BorderLayout.WEST);
        mainPanel.add(header, BorderLayout.NORTH);

        // --- TABELLA ---
        String[] cols = {"ID", "Tipo", "Descrizione", "Stato", "Priorità", "Data Scadenza", "Coltivatore", "Lotto"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);

        // APPLICHIAMO LO STILE UIUTILS
        UIUtils.styleTable(table);

        // --> INTEGRAZIONE SQL AVANZATA: COLORIAMO I DATI <--
        // Applichiamo un renderer speciale alle colonne Stato (3) e Priorità (4)
        table.getColumnModel().getColumn(3).setCellRenderer(new StatusRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new PriorityRenderer());

        // Menu Tasto Destro
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem itemCompletata = new JMenuItem("✅ Segna come COMPLETATA");
        JMenuItem itemInCorso = new JMenuItem("🚧 Segna come IN CORSO");
        popupMenu.add(itemInCorso);
        popupMenu.add(itemCompletata);
        table.setComponentPopupMenu(popupMenu);

        itemCompletata.addActionListener(e -> cambiaStato("completata"));
        itemInCorso.addActionListener(e -> cambiaStato("in_corso"));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(230,230,230)));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(UIUtils.COL_BG);
        tableContainer.setBorder(new EmptyBorder(20, 0, 20, 0));
        tableContainer.add(scroll);

        mainPanel.add(tableContainer, BorderLayout.CENTER);

        // --- FOOTER ---
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(UIUtils.COL_BG);

        JButton btnRefresh = UIUtils.createStyledButton("Aggiorna");
        btnRefresh.setBackground(new Color(100, 100, 100)); // Grigio
        btnRefresh.addActionListener(e -> caricaAttivita());

        JButton btnAdd = UIUtils.createStyledButton("+ Aggiungi Attività");
        btnAdd.setBackground(new Color(255, 152, 0)); // Arancione
        btnAdd.addActionListener(e -> dialogNuovaAttivita());

        footer.add(btnRefresh);
        footer.add(btnAdd);
        mainPanel.add(footer, BorderLayout.SOUTH);

        caricaAttivita();
        setVisible(true);
    }

    // ... (metodi caricaAttivita, cambiaStato, dialogNuovaAttivita restano identici a prima, copiali se vuoi ma la logica non cambia) ...
    // Riporto i metodi chiave per completezza:

    private void caricaAttivita() {
        AttivitaDAO dao = new AttivitaDAO();
        List<Attivita> lista = dao.getAttivitaByProgetto(progetto.getId());
        tableModel.setRowCount(0);
        for(Attivita a : lista) {
            tableModel.addRow(new Object[]{
                    a.getId(), a.getTipo(), a.getDescrizione(), a.getStato(),
                    a.getPriorita(), a.getDataPianificata(), a.getNomeColtivatore(), a.getNomeLotto()
            });
        }
    }

    private void cambiaStato(String nuovoStato) {
        int row = table.getSelectedRow();
        if(row == -1) { JOptionPane.showMessageDialog(this, "Seleziona una riga!"); return; }
        int idAtt = (int) tableModel.getValueAt(row, 0);
        if(new AttivitaDAO().aggiornaStato(idAtt, nuovoStato)) caricaAttivita();
    }

    private void dialogNuovaAttivita() {
        AttivitaDAO attDao = new AttivitaDAO();
        LottoDAO lottoDao = new LottoDAO();
        List<Utente> coltivatori = attDao.getColtivatoriDisponibili();
        List<Lotto> lotti = lottoDao.getLottiDi(proprietario.getId());

        if(lotti.isEmpty()) { JOptionPane.showMessageDialog(this, "Nessun lotto disponibile."); return; }

        JComboBox<String> cmbTipo = new JComboBox<>(new String[]{"semina", "irrigazione", "monitoraggio", "raccolta", "concimazione"});
        JTextField txtDesc = new JTextField();
        JComboBox<String> cmbPrio = new JComboBox<>(new String[]{"bassa", "media", "alta"});
        JTextField txtData = new JTextField("2025-06-25 09:00");

        JComboBox<String> cmbColt = new JComboBox<>();
        for(Utente u : coltivatori) cmbColt.addItem(u.getId() + " - " + u.getNomeCompleto());

        JComboBox<String> cmbLotto = new JComboBox<>();
        for(Lotto l : lotti) cmbLotto.addItem(l.getId() + " - " + l.getNome());

        Object[] msg = {
                "Tipo:", cmbTipo, "Descrizione:", txtDesc, "Priorità:", cmbPrio,
                "Data (yyyy-MM-dd HH:mm):", txtData, "Coltivatore:", cmbColt, "Lotto:", cmbLotto
        };

        if(JOptionPane.showConfirmDialog(this, msg, "Nuova Attività", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                int idColt = Integer.parseInt(cmbColt.getSelectedItem().toString().split(" - ")[0]);
                int idLotto = Integer.parseInt(cmbLotto.getSelectedItem().toString().split(" - ")[0]);
                if(attDao.creaAttivita((String)cmbTipo.getSelectedItem(), txtDesc.getText(),
                        (String)cmbPrio.getSelectedItem(), txtData.getText(), idColt, idLotto, progetto.getId())) {
                    caricaAttivita();
                }
            } catch (Exception ex) { ex.printStackTrace(); }
        }
    }

    // =================================================================================
    // CLASSI PER IL RENDERING COLORATO (VISUALIZZAZIONE SQL "INTELLIGENTE")
    // =================================================================================

    // Colora lo stato: Verde se completata, Blu se in corso
    class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSel, boolean hasFocus, int row, int col) {
            Component c = super.getTableCellRendererComponent(table, value, isSel, hasFocus, row, col);
            String val = (String) value;
            setFont(UIUtils.FONT_BOLD); // Grassetto
            setHorizontalAlignment(JLabel.CENTER);

            if ("completata".equalsIgnoreCase(val)) {
                setForeground(new Color(34, 139, 34)); // Verde foresta
                setText("✅ " + val.toUpperCase());
            } else if ("in_corso".equalsIgnoreCase(val)) {
                setForeground(new Color(30, 144, 255)); // Blu
                setText("🚧 " + val.toUpperCase());
            } else {
                setForeground(Color.GRAY);
                setText("⏳ " + val);
            }
            return c;
        }
    }

    // Colora la priorità: Rosso se Alta
    class PriorityRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSel, boolean hasFocus, int row, int col) {
            Component c = super.getTableCellRendererComponent(table, value, isSel, hasFocus, row, col);
            String val = (String) value;
            setHorizontalAlignment(JLabel.CENTER);

            if ("alta".equalsIgnoreCase(val)) {
                setForeground(Color.RED);
                setFont(UIUtils.FONT_BOLD);
                setText("🔥 ALTA");
            } else if ("media".equalsIgnoreCase(val)) {
                setForeground(new Color(255, 140, 0)); // Arancione scuro
                setText("🔸 Media");
            } else {
                setForeground(new Color(46, 125, 50)); // Verde
                setText("🔹 Bassa");
            }
            return c;
        }
    }
}
