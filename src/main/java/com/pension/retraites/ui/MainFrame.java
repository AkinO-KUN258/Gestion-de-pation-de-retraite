package com.pension.retraites.ui;

import com.formdev.flatlaf.FlatLightLaf;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;

@Component
public class MainFrame extends JFrame {

    private final PersonnePanel personnePanel;
    private final TarifPanel tarifPanel;
    private final PayerPanel payerPanel;
    private final ConjointPanel conjointPanel;
    private final StatistiquePanel statistiquePanel;

    public MainFrame(PersonnePanel personnePanel,
                     TarifPanel tarifPanel,
                     PayerPanel payerPanel,
                     ConjointPanel conjointPanel,
                     StatistiquePanel statistiquePanel) {
        this.personnePanel = personnePanel;
        this.tarifPanel = tarifPanel;
        this.payerPanel = payerPanel;
        this.conjointPanel = conjointPanel;
        this.statistiquePanel = statistiquePanel;

        // Configurer FlatLaf Theme
        try {
            FlatLightLaf.setup();
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception ex) {
            System.err.println("Impossible de charger le thème FlatLaf: " + ex.getMessage());
        }

        initUI();
    }

    private void initUI() {
        setTitle("Application Desktop - Gestion des Pensions des Retraités (Spring Boot 3 / Java 21)");
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Barre d'onglets principale
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(tabbedPane.getFont().deriveFont(Font.BOLD, 13f));

        tabbedPane.addTab("👥 Pensionnaires (PERSONNE)", personnePanel);
        tabbedPane.addTab("🏷️ Barème Tarifs (TARIF)", tarifPanel);
        tabbedPane.addTab("💳 Règlements Pensions (PAYER)", payerPanel);
        tabbedPane.addTab("💍 Pensions Réversibles 40% (CONJOINT)", conjointPanel);
        tabbedPane.addTab("📊 Statistiques & Histogramme", statistiquePanel);

        // Événement d'actualisation des données lors du changement d'onglet
        tabbedPane.addChangeListener(e -> {
            int selectedIndex = tabbedPane.getSelectedIndex();
            switch (selectedIndex) {
                case 0 -> personnePanel.loadDiplomes();
                case 2 -> payerPanel.refreshCombos();
                case 3 -> conjointPanel.loadData();
                case 4 -> statistiquePanel.updateChart();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);
    }
}
