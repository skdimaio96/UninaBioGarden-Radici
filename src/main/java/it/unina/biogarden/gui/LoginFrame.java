package it.unina.biogarden.gui;

import it.unina.biogarden.dao.BioGardenDAO;
import it.unina.biogarden.model.Utente;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.net.URL;

public class LoginFrame extends JFrame {

    // --- COLORI & STILE ---
    private final Color COL_PRIMARY = new Color(33, 110, 78);   // Verde Foresta
    private final Color COL_TEXT_GRAY = new Color(100, 100, 100);
    private final Font FONT_BRAND = new Font("Palatino Linotype", Font.BOLD, 42);

    private CardLayout cardLayout;
    private JPanel cardsPanel;

    // Campi del Form
    private JTextField txtLogEmail;
    private JPasswordField txtLogPass;
    private JTextField txtRegNome, txtRegCognome, txtRegEmail;
    private JPasswordField txtRegPass;
    private JComboBox<String> comboRuolo;

    public LoginFrame() {
        super("RADICI - Accesso al sistema");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 620);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new GridLayout(1, 2));

        // =================================================================
        // 1. LATO SINISTRO (BRANDING & ATMOSFERA)
        // =================================================================
        JPanel leftPanel = new ImagePanel("/bg.jpg");
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(new EmptyBorder(0, 50, 0, 50));

        // Titolo
        JLabel lblTitle = new JLabel();
        lblTitle.setFont(FONT_BRAND);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTitle.setText("<html><span style='text-shadow: 2px 2px 4px #000000;'>RADICI</span></html>");

        // --- SOTTOTITOLO MODIFICATO (Niente IA) ---
        JLabel lblSubtitle = new JLabel("<html><div style='text-align: center; letter-spacing: 1px;'>Coltiviamo la passione per la terra,<br>con cura e dedizione.</div></html>");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblSubtitle.setForeground(new Color(230, 230, 230));
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        // ------------------------------------------

        // Separatore
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(80, 3));
        sep.setForeground(new Color(144, 238, 144));
        sep.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Assemblaggio Sinistro
        leftPanel.add(Box.createVerticalGlue());
        leftPanel.add(lblTitle);
        leftPanel.add(Box.createVerticalStrut(15));
        leftPanel.add(sep);
        leftPanel.add(Box.createVerticalStrut(20));
        leftPanel.add(lblSubtitle);
        leftPanel.add(Box.createVerticalGlue());

        JLabel lblFooter = new JLabel("Progetto UninaBioGarden 2025");
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblFooter.setForeground(new Color(255, 255, 255, 180));
        lblFooter.setAlignmentX(Component.CENTER_ALIGNMENT);
        leftPanel.add(lblFooter);
        leftPanel.add(Box.createVerticalStrut(20));


        // =================================================================
        // 2. LATO DESTRO (FORM PULITO)
        // =================================================================
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(Color.WHITE);

        // Header Switch
        JPanel switchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 50, 35));
        switchPanel.setOpaque(false);

        JLabel lblBtnLogin = createClickableLabel("Accedi", true);
        JLabel lblBtnRegister = createClickableLabel("Registrati", false);

        switchPanel.add(lblBtnLogin);
        switchPanel.add(lblBtnRegister);

        // CardLayout Centrale
        cardLayout = new CardLayout();
        cardsPanel = new JPanel(cardLayout);
        cardsPanel.setOpaque(false);

        cardsPanel.add(createLoginPanel(), "LOGIN");
        cardsPanel.add(createRegisterPanel(), "REGISTER");

        // Logica Switch
        lblBtnLogin.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(cardsPanel, "LOGIN");
                styleSwitchLabel(lblBtnLogin, true);
                styleSwitchLabel(lblBtnRegister, false);
            }
        });

        lblBtnRegister.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(cardsPanel, "REGISTER");
                styleSwitchLabel(lblBtnRegister, true);
                styleSwitchLabel(lblBtnLogin, false);
            }
        });

        rightPanel.add(switchPanel, BorderLayout.NORTH);
        rightPanel.add(cardsPanel, BorderLayout.CENTER);

        add(leftPanel);
        add(rightPanel);
        setVisible(true);
    }

    // =================================================================
    // LOGICA DI BUSINESS
    // =================================================================
    private void actionLogin() {
        String email = txtLogEmail.getText(); String pwd = new String(txtLogPass.getPassword());
        if(email.isEmpty() || pwd.isEmpty()) { JOptionPane.showMessageDialog(this, "Inserisci le credenziali."); return; }
        BioGardenDAO dao = new BioGardenDAO(); Utente u = dao.login(email, pwd);
        if (u != null) { dispose(); new BioGardenHome(u); }
        else { JOptionPane.showMessageDialog(this, "Credenziali non valide.", "Accesso Negato", JOptionPane.ERROR_MESSAGE); }
    }

    private void actionRegister() {
        String n = txtRegNome.getText(); String c = txtRegCognome.getText();
        String e = txtRegEmail.getText(); String p = new String(txtRegPass.getPassword());
        String r = (String)comboRuolo.getSelectedItem();
        if (n.isEmpty() || e.isEmpty() || p.isEmpty()) { JOptionPane.showMessageDialog(this, "Compila tutti i campi obbligatori."); return; }
        if (new BioGardenDAO().registraUtente(n, c, e, p, r)) {
            JOptionPane.showMessageDialog(this, "Benvenuto in RADICI!\nAccount creato. Ora puoi accedere.");
            cardLayout.show(cardsPanel, "LOGIN");
            styleSwitchLabel((JLabel)((JPanel)cardsPanel.getParent().getComponent(0)).getComponent(0), true);
        } else { JOptionPane.showMessageDialog(this, "Impossibile registrare. Email già in uso.", "Errore", JOptionPane.ERROR_MESSAGE); }
    }

    // =================================================================
    // PANNELLI INTERNI
    // =================================================================
    private JPanel createLoginPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(30, 70, 30, 70));

        JLabel title = new JLabel("Bentornato");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(COL_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtLogEmail = createMaterialField("Email");
        txtLogPass = createMaterialPasswordField("Password");
        JButton btn = createStyledButton("ACCEDI");
        btn.addActionListener(ev -> actionLogin());

        p.add(Box.createVerticalGlue());
        p.add(title);
        p.add(Box.createVerticalStrut(40));
        p.add(txtLogEmail);
        p.add(Box.createVerticalStrut(25));
        p.add(txtLogPass);
        p.add(Box.createVerticalStrut(50));
        p.add(btn);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JPanel createRegisterPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(10, 70, 10, 70));

        txtRegNome = createMaterialField("Nome"); txtRegCognome = createMaterialField("Cognome");
        txtRegEmail = createMaterialField("Email"); txtRegPass = createMaterialPasswordField("Password");

        String[] ruoli = {"proprietario", "coltivatore"};
        comboRuolo = new JComboBox<>(ruoli);
        comboRuolo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comboRuolo.setBackground(Color.WHITE);
        comboRuolo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        ((JComponent)comboRuolo.getRenderer()).setBorder(new EmptyBorder(5,10,5,10));

        JButton btn = createStyledButton("CREA ACCOUNT");
        btn.addActionListener(ev -> actionRegister());

        p.add(txtRegNome); p.add(Box.createVerticalStrut(12));
        p.add(txtRegCognome); p.add(Box.createVerticalStrut(12));
        p.add(txtRegEmail); p.add(Box.createVerticalStrut(12));
        p.add(txtRegPass); p.add(Box.createVerticalStrut(12));

        JLabel lblR = new JLabel("Ruolo:");
        lblR.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblR.setForeground(COL_TEXT_GRAY);
        lblR.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lblR); p.add(Box.createVerticalStrut(5));
        p.add(comboRuolo); p.add(Box.createVerticalStrut(30)); p.add(btn);
        return p;
    }

    // =================================================================
    // STILI E HELPERS
    // =================================================================
    private JTextField createMaterialField(String ph) {
        JTextField t = new JTextField();
        t.setBorder(BorderFactory.createTitledBorder(new MatteBorder(0,0,2,0, new Color(220,220,220)), ph, 0,0, new Font("Segoe UI", Font.PLAIN, 12), COL_TEXT_GRAY));
        t.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        t.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        t.setOpaque(false);
        return t;
    }
    private JPasswordField createMaterialPasswordField(String ph) {
        JPasswordField t = new JPasswordField();
        t.setBorder(BorderFactory.createTitledBorder(new MatteBorder(0,0,2,0, new Color(220,220,220)), ph, 0,0, new Font("Segoe UI", Font.PLAIN, 12), COL_TEXT_GRAY));
        t.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        t.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        t.setOpaque(false);
        return t;
    }
    private JButton createStyledButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(COL_PRIMARY); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(COL_PRIMARY.brighter()); }
            public void mouseExited(MouseEvent e) { b.setBackground(COL_PRIMARY); }
        });
        return b;
    }
    private JLabel createClickableLabel(String t, boolean sel) { JLabel l = new JLabel(t); styleSwitchLabel(l, sel); return l; }
    private void styleSwitchLabel(JLabel l, boolean sel) {
        l.setFont(new Font("Segoe UI", sel ? Font.BOLD : Font.PLAIN, sel ? 18 : 16));
        l.setForeground(sel ? COL_PRIMARY : COL_TEXT_GRAY);
        l.setCursor(new Cursor(Cursor.HAND_CURSOR));
        l.setBorder(sel ? new MatteBorder(0,0,3,0, COL_PRIMARY) : new EmptyBorder(0,0,3,0));
    }

    // =================================================================
    // GESTIONE IMMAGINE LATO SINISTRO
    // =================================================================
    class ImagePanel extends JPanel {
        private Image img;
        public ImagePanel(String resourcePath) {
            try { URL url = getClass().getResource(resourcePath); if (url != null) img = ImageIO.read(url); } catch (IOException e) { e.printStackTrace(); }
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (img != null) {
                // Disegna e applica overlay scuro
                g.drawImage(img, 0, 0, getWidth(), getHeight(), this);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setColor(new Color(0, 0, 0, 120));
                g2d.fillRect(0, 0, getWidth(), getHeight());
            } else { g.setColor(COL_PRIMARY); g.fillRect(0, 0, getWidth(), getHeight()); }
        }
    }
}