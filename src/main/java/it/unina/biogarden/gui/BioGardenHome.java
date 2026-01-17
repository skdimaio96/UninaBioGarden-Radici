package it.unina.biogarden.gui;

import it.unina.biogarden.dao.LottoDAO;
import it.unina.biogarden.dao.ProgettoDAO;
import it.unina.biogarden.model.Utente;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class BioGardenHome extends JFrame {

    public BioGardenHome(Utente utente) {
        // SETUP FINESTRA
        super("RADICI - Dashboard Professionale");
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // =============================================================
        // 1. HERO HEADER (Sfondo fotografico + Info Utente)
        // =============================================================
        JPanel heroPanel = UIUtils.createImagePanel("/header_texture.jpg");
        heroPanel.setPreferredSize(new Dimension(getWidth(), 150)); // Altezza fissa
        heroPanel.setLayout(new BorderLayout());
        heroPanel.setBorder(new EmptyBorder(15, 30, 15, 30)); // Margini interni

        // --- SINISTRA: Titolo e Saluto ---
        JPanel titleContainer = new JPanel(new GridLayout(2, 1));
        titleContainer.setOpaque(false); // Trasparente per vedere lo sfondo

        JLabel lblBrand = new JLabel("RADICI");
        lblBrand.setFont(new Font("Palatino Linotype", Font.BOLD, 42)); // Font più grande
        lblBrand.setForeground(Color.WHITE); // Bianco puro
        // Aggiungiamo un'ombra nera leggera al testo per renderlo leggibile su qualsiasi foto
        lblBrand.setBorder(new EmptyBorder(0,0,5,0));

        JLabel lblWelcome = new JLabel("Bentornato, " + utente.getNomeCompleto());
        lblWelcome.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        lblWelcome.setForeground(new Color(240, 240, 240)); // Bianco sporco

        titleContainer.add(lblBrand);
        titleContainer.add(lblWelcome);

        // --- DESTRA IN ALTO: Bottone Logout ---
        JPanel topRightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topRightPanel.setOpaque(false);

        JButton btnLogout = new JButton("Esci");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogout.setOpaque(false);
        btnLogout.setContentAreaFilled(false); // Rende il bottone trasparente
        btnLogout.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1)); // Bordo bianco
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.setPreferredSize(new Dimension(80, 30));

        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        topRightPanel.add(btnLogout);

        // --- DESTRA IN BASSO: Quick Stats (Card riassuntive) ---
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(new EmptyBorder(10, 0, 0, 0)); // Spazio dal bottone esci

        // Recuperiamo i dati reali dal DB
        int nLotti = new LottoDAO().getLottiDi(utente.getId()).size();
        int nProgetti = new ProgettoDAO().getAllProgetti().size();

        statsPanel.add(createTransparentCard("I tuoi Lotti", String.valueOf(nLotti)));
        statsPanel.add(createTransparentCard("Progetti Attivi", String.valueOf(nProgetti)));

        // --- ASSEMBLAGGIO HEADER ---
        // Usiamo un pannello "Destro" che contiene sia il bottone (sopra) che le stats (sotto)
        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.setOpaque(false);
        rightContainer.add(topRightPanel, BorderLayout.NORTH);
        rightContainer.add(statsPanel, BorderLayout.SOUTH);

        heroPanel.add(titleContainer, BorderLayout.WEST);  // Scritte a sinistra
        heroPanel.add(rightContainer, BorderLayout.EAST);  // Tutto il resto a destra

        add(heroPanel, BorderLayout.NORTH);

        // =============================================================
        // 2. TABBED PANE
        // =============================================================
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(Color.WHITE);
        tabbedPane.setFocusable(false);

        UIManager.put("TabbedPane.tabInsets", new Insets(10, 20, 10, 20));

        // Caricamento Icone (con controllo null safe)
        ImageIcon iconLotti = UIUtils.loadIcon("/tab_lotti.png", 24, 24);
        ImageIcon iconProgetti = UIUtils.loadIcon("/tab_progetti.png", 24, 24);
        ImageIcon iconStats = UIUtils.loadIcon("/tab_stats.png", 24, 24);
        ImageIcon iconNotifiche = UIUtils.loadIcon("/tab_notifiche.png", 24, 24);

        tabbedPane.addTab("Lotti", iconLotti, new PannelloLotti(utente));
        tabbedPane.addTab("Progetti", iconProgetti, new PannelloProgetti(utente));
        tabbedPane.addTab("Report", iconStats, new PannelloStats(utente));
        tabbedPane.addTab("Notifiche", iconNotifiche, new PannelloNotifiche(utente));

        add(tabbedPane, BorderLayout.CENTER);
        setVisible(true);
    }

    // Helper per creare le "Card" trasparenti nell'header
    private JPanel createTransparentCard(String title, String value) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255,255,255, 120), 1),
                new EmptyBorder(5, 15, 5, 15)
        ));

        JLabel lblVal = new JLabel(value);
        lblVal.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblVal.setForeground(Color.WHITE);
        lblVal.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTitle.setForeground(new Color(230, 230, 230));
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);

        p.add(lblVal, BorderLayout.CENTER);
        p.add(lblTitle, BorderLayout.SOUTH);

        return p;
    }
}