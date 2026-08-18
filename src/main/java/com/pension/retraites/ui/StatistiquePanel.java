package com.pension.retraites.ui;

import com.pension.retraites.service.StatistiqueService;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.CategoryDataset;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;

@Component
public class StatistiquePanel extends JPanel {

    private final StatistiqueService statistiqueService;

    private final JPanel chartContainer;
    private final JComboBox<String> comboChartType;

    public StatistiquePanel(StatistiqueService statistiqueService) {
        this.statistiqueService = statistiqueService;
        setLayout(new BorderLayout(10, 10));

        // Panel de contrôle en haut
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        controlPanel.setBorder(BorderFactory.createTitledBorder("Choix du Graphique (Histogramme)"));

        comboChartType = new JComboBox<>(new String[]{
                "Montant Total des Pensions Payées par Mois",
                "Répartition des Pensionnaires par Statut (Vivant / Décédé)"
        });

        JButton btnActualiser = new JButton("Actualiser le Graphique 🔄");

        controlPanel.add(new JLabel("Type de Statistiques :"));
        controlPanel.add(comboChartType);
        controlPanel.add(btnActualiser);

        add(controlPanel, BorderLayout.NORTH);

        // Conteneur du Graphique JFreeChart
        chartContainer = new JPanel(new BorderLayout());
        chartContainer.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(chartContainer, BorderLayout.CENTER);

        comboChartType.addActionListener(e -> updateChart());
        btnActualiser.addActionListener(e -> updateChart());

        updateChart();
    }

    public void updateChart() {
        chartContainer.removeAll();

        int selectedIndex = comboChartType.getSelectedIndex();
        JFreeChart chart;

        if (selectedIndex == 0) {
            CategoryDataset dataset = statistiqueService.createMonthlyPensionDataset();
            chart = ChartFactory.createBarChart(
                    "Histogramme : Montant Total des Pensions Payées par Mois",
                    "Mois - Année",
                    "Montant Total (Ar)",
                    dataset,
                    PlotOrientation.VERTICAL,
                    true, true, false
            );
        } else {
            CategoryDataset dataset = statistiqueService.createPersonneStatutDataset();
            chart = ChartFactory.createBarChart(
                    "Histogramme : Répartition des Pensionnaires (Vivant vs Décédé)",
                    "Statut",
                    "Nombre de Personnes",
                    dataset,
                    PlotOrientation.VERTICAL,
                    true, true, false
            );
        }

        // Personnaliser le style du graphique
        chart.setBackgroundPaint(Color.WHITE);
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setDisplayToolTips(true);

        chartContainer.add(chartPanel, BorderLayout.CENTER);
        chartContainer.revalidate();
        chartContainer.repaint();
    }
}
