package com.pension.retraites.ui;

import com.pension.retraites.model.Tarif;
import com.pension.retraites.service.TarifService;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

@Component
public class TarifPanel extends JPanel {

    private final TarifService tarifService;

    private final JTable table;
    private final DefaultTableModel tableModel;

    private final JTextField txtNumTarif = new JTextField(15);
    private final JTextField txtDiplome = new JTextField(15);
    private final JTextField txtCategorie = new JTextField(15);
    private final JTextField txtMontant = new JTextField(15);

    private final JButton btnNouveau = new JButton("Nouveau");
    private final JButton btnEnregistrer = new JButton("Enregistrer");
    private final JButton btnSupprimer = new JButton("Supprimer");
    private final JButton btnRafraichir = new JButton("Rafraîchir");

    public TarifPanel(TarifService tarifService) {
        this.tarifService = tarifService;
        setLayout(new BorderLayout(10, 10));

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Formulaire de Gestion des Tarifs"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("N° Tarif :"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtNumTarif, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Diplôme :"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtDiplome, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Catégorie :"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtCategorie, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Montant (Ar) :"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtMontant, gbc);

        // Buttons Panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnPanel.add(btnNouveau);
        btnPanel.add(btnEnregistrer);
        btnPanel.add(btnSupprimer);
        btnPanel.add(btnRafraichir);

        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        formPanel.add(btnPanel, gbc);

        add(formPanel, BorderLayout.NORTH);

        // Table Panel
        String[] columns = {"N° Tarif", "Diplôme", "Catégorie", "Montant (Ar)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Liste des Tarifs"));
        add(scrollPane, BorderLayout.CENTER);

        // Event Listeners
        btnNouveau.addActionListener(e -> clearForm());
        btnEnregistrer.addActionListener(e -> saveTarif());
        btnSupprimer.addActionListener(e -> deleteTarif());
        btnRafraichir.addActionListener(e -> loadData());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                txtNumTarif.setText(tableModel.getValueAt(row, 0).toString());
                txtNumTarif.setEditable(false);
                txtDiplome.setText(tableModel.getValueAt(row, 1).toString());
                txtCategorie.setText(tableModel.getValueAt(row, 2).toString());
                txtMontant.setText(tableModel.getValueAt(row, 3).toString());
            }
        });

        loadData();
    }

    private void clearForm() {
        txtNumTarif.setText("");
        txtNumTarif.setEditable(true);
        txtDiplome.setText("");
        txtCategorie.setText("");
        txtMontant.setText("");
        table.clearSelection();
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<Tarif> tarifs = tarifService.getAllTarifs();
        for (Tarif t : tarifs) {
            tableModel.addRow(new Object[]{
                    t.getNumTarif(),
                    t.getDiplome(),
                    t.getCategorie(),
                    t.getMontant()
            });
        }
    }

    private void saveTarif() {
        String numTarif = txtNumTarif.getText().trim();
        String diplome = txtDiplome.getText().trim();
        String categorie = txtCategorie.getText().trim();
        String montantStr = txtMontant.getText().trim();

        if (numTarif.isEmpty() || diplome.isEmpty() || categorie.isEmpty() || montantStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs obligatoires.", "Erreur Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal montant;
        try {
            montant = new BigDecimal(montantStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Montant invalide.", "Erreur Format", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Tarif tarif = Tarif.builder()
                .numTarif(numTarif)
                .diplome(diplome)
                .categorie(categorie)
                .montant(montant)
                .build();

        try {
            tarifService.saveTarif(tarif);
            JOptionPane.showMessageDialog(this, "Tarif enregistré avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur lors de l'enregistrement : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteTarif() {
        String numTarif = txtNumTarif.getText().trim();
        if (numTarif.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un tarif à supprimer.", "Information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Êtes-vous sûr de vouloir supprimer le tarif " + numTarif + " ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                tarifService.deleteTarif(numTarif);
                JOptionPane.showMessageDialog(this, "Tarif supprimé avec succès.", "Succès", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur lors de la suppression : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
