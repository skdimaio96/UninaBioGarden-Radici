package it.unina.biogarden.gui;

import it.unina.biogarden.dao.ReportDAO;
import it.unina.biogarden.model.Utente;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class PannelloStats extends JPanel {

    private Utente utente;
    private JPanel chartContainer;

    public PannelloStats(Utente utente) {
        this.utente = utente;
        setLayout(new BorderLayout());
        setBackground(UIUtils.COL_BG); // Sfondo uniforme
        setBorder(new EmptyBorder(30, 30, 30, 30));

        // --- HEADER ---
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIUtils.COL_BG);

        JLabel lblTitolo = new JLabel("Report Produzione");
        lblTitolo.setFont(UIUtils.FONT_TITLE);
        lblTitolo.setForeground(UIUtils.COL_PRIMARY);

        JLabel lblSub = new JLabel("Analisi grafica delle raccolte effettuate.");
        lblSub.setFont(UIUtils.FONT_GENERAL);
        lblSub.setForeground(Color.GRAY);

        JPanel titlePanel = new JPanel(new GridLayout(2,1));
        titlePanel.setBackground(UIUtils.COL_BG);
        titlePanel.add(lblTitolo);
        titlePanel.add(lblSub);

        // Pannello Bottoni
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(UIUtils.COL_BG);

        // Bottone Dati Demo (Arancione)
        JButton btnDemo = UIUtils.createStyledButton("⚡ Genera Dati Demo");
        btnDemo.setBackground(new Color(255, 152, 0));
        btnDemo.addActionListener(e -> generaDemo());

        // Bottone Aggiorna (Verde)
        JButton btnRefresh = UIUtils.createStyledButton("Aggiorna");
        btnRefresh.addActionListener(e -> ricaricaGrafico());

        btnPanel.add(btnDemo);
        btnPanel.add(btnRefresh);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(btnPanel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // --- CONTENITORE GRAFICO ---
        chartContainer = new JPanel(new BorderLayout());
        chartContainer.setBackground(Color.WHITE);
        // Aggiungiamo un bordo sottile ed elegante al grafico
        chartContainer.setBorder(BorderFactory.createLineBorder(new Color(230,230,230), 1));

        // Margine tra header e grafico
        JPanel bodyPanel = new JPanel(new BorderLayout());
        bodyPanel.setBackground(UIUtils.COL_BG);
        bodyPanel.setBorder(new EmptyBorder(20, 0, 0, 0));
        bodyPanel.add(chartContainer);

        add(bodyPanel, BorderLayout.CENTER);

        ricaricaGrafico();
    }

    private void generaDemo() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Vuoi generare dati casuali per testare il grafico?",
                "Demo Mode", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            ReportDAO dao = new ReportDAO();
            if (dao.generaDatiDemo(utente.getId())) {
                JOptionPane.showMessageDialog(this, "Dati generati con successo!");
                ricaricaGrafico();
            } else {
                JOptionPane.showMessageDialog(this, "Errore generazione dati (forse hai già dei lotti).");
            }
        }
    }

    private void ricaricaGrafico() {
        chartContainer.removeAll();

        ReportDAO dao = new ReportDAO();
        DefaultCategoryDataset dataset = dao.getStatisticheRaccolto(utente.getId());

        if (dataset.getColumnCount() == 0) {
            JLabel lblNoData = new JLabel("<html><center>Nessun dato disponibile.<br>Usa il tasto 'Genera Dati Demo' per testare.</center></html>", SwingConstants.CENTER);
            lblNoData.setFont(new Font("Segoe UI", Font.ITALIC, 16));
            lblNoData.setForeground(Color.GRAY);
            chartContainer.add(lblNoData, BorderLayout.CENTER);
        } else {
            JFreeChart barChart = ChartFactory.createBarChart(
                    "", "Coltura", "Quantità (kg)",
                    dataset, PlotOrientation.VERTICAL, true, true, false);

            barChart.setBackgroundPaint(Color.WHITE);
            CategoryPlot plot = barChart.getCategoryPlot();
            plot.setBackgroundPaint(Color.WHITE);
            plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
            plot.setOutlineVisible(false); // Toglie il bordo brutto interno

            BarRenderer renderer = (BarRenderer) plot.getRenderer();
            renderer.setSeriesPaint(0, UIUtils.COL_PRIMARY);
            renderer.setSeriesPaint(1, new Color(133, 202, 133)); // Verde pastello
            renderer.setSeriesPaint(2, new Color(255, 193, 7));   // Giallo/Arancio

            ChartPanel chartPanel = new ChartPanel(barChart);
            chartPanel.setBorder(null);
            chartContainer.add(chartPanel, BorderLayout.CENTER);
        }

        chartContainer.revalidate();
        chartContainer.repaint();
    }
}