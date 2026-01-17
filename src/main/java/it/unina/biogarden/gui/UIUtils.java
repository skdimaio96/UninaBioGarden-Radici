package it.unina.biogarden.gui;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.net.URL;

public class UIUtils {

    // --- PALETTE COLORI PREMIUM ---
    public static final Color COL_PRIMARY = new Color(33, 110, 78);
    public static final Color COL_ACCENT  = new Color(66, 163, 98);
    public static final Color COL_BG      = new Color(242, 245, 242);
    public static final Color COL_CARD_BG = Color.WHITE;

    // ECCO LA VARIABILE CHE MANCAVA:
    public static final Color COL_TEXT    = new Color(50, 50, 50);      // Grigio scuro standard
    public static final Color COL_TEXT_DARK = new Color(40, 40, 40);    // Grigio quasi nero

    // --- FONT ---
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_GENERAL = new Font("Segoe UI", Font.PLAIN, 14);

    /**
     * Carica un'icona dalle risorse e la ridimensiona
     */
    public static ImageIcon loadIcon(String path, int width, int height) {
        try {
            URL url = UIUtils.class.getResource(path);
            if (url != null) {
                Image img = ImageIO.read(url);
                Image scaled = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                return new ImageIcon(scaled);
            } else {
                // Se non trova l'icona, non stampare errore per non sporcare la console, ritorna null
                return null;
            }
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Crea un pannello con immagine di sfondo (per l'Header)
     */
    public static JPanel createImagePanel(String resourcePath) {
        return new JPanel() {
            Image img = null;
            {
                try {
                    URL url = getClass().getResource(resourcePath);
                    if (url != null) img = ImageIO.read(url);
                } catch (Exception e) { e.printStackTrace(); }
            }
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (img != null) {
                    g.drawImage(img, 0, 0, getWidth(), getHeight(), this);
                    Graphics2D g2d = (Graphics2D) g;
                    GradientPaint gp = new GradientPaint(0, 0, new Color(0,0,0, 180),
                            getWidth(), 0, new Color(33,110,78, 100));
                    g2d.setPaint(gp);
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                } else {
                    g.setColor(COL_PRIMARY);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(40);
        table.setFont(FONT_GENERAL);
        table.setSelectionBackground(new Color(220, 240, 220));
        table.setSelectionForeground(Color.BLACK);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setGridColor(new Color(230, 230, 230));

        table.getTableHeader().setFont(FONT_BOLD);
        table.getTableHeader().setBackground(COL_PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setOpaque(true);
        table.getTableHeader().setPreferredSize(new Dimension(0, 45));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            // Fix per il bordo del focus
            Border noFocusBorder = new EmptyBorder(1, 1, 1, 1);

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSel, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSel, hasFocus, row, col);
                setHorizontalAlignment(JLabel.CENTER);
                if (!isSel) c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 252, 248));
                setBorder(noFocusBorder);
                return c;
            }
        });
    }

    public static JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(COL_PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 25, 10, 25));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { btn.setBackground(COL_ACCENT); }
            public void mouseExited(java.awt.event.MouseEvent evt) { btn.setBackground(COL_PRIMARY); }
        });
        return btn;
    }
}