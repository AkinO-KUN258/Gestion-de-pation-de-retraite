package com.pension.retraites.ui;

import com.pension.retraites.model.Conjoint;
import com.pension.retraites.service.ConjointService;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

@Component
public class ConjointPanel extends JPanel {

    private final ConjointService conjointService;

    private final JTable table;
    private final DefaultTableModel tableModel;

    private final JTextField txtNumPension = new JTextField(15);
    private final JTextField txtNomConjoint = new JTextField(15);
    private final JTextField txtPrenomConjoint = new JTextField(15);
    private final JTextField txtMontant = new JTextField(15);

    private final JButton btnNouveau = new JButton("Nouveau");
    private final JButton btnEnregistrer = new JButton("Enregistrer");
    private final JButton btnSupprimer = new JButton("Supprimer");
    private final JButton btnRafraichir = new JButton("Rafraîchir");

    private final DecimalFormat currencyFormatter;

    public ConjointPanel(ConjointService conjointService) {
        this.conjointService = conjointService;
        setLayout(new BorderLayout(10, 10));

        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.FRENCH);
        symbols.setGroupingSeparator(' ');
        currencyFormatter = new DecimalFormat("#,###.00", symbols);

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Gestion des Pensions de Conjoints (40%)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("N° Pension :"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtNumPension, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Nom Conjoint :"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtNomConjoint, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Prénom Conjoint :"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtPrenomConjoint, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Montant Pension (40% Ar) :"), gbc);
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
        String[] columns = {"N° Pension", "Nom Conjoint", "Prénom Conjoint", "Montant Pension (Ar)"};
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
        scrollPane.setBorder(BorderFactory.createTitledBorder("Liste des Pensions Conjoints"));
        add(scrollPane, BorderLayout.CENTER);

        // Event Listeners
        btnNouveau.addActionListener(e -> clearForm());
        btnEnregistrer.addActionListener(e -> saveConjoint());
        btnSupprimer.addActionListener(e -> deleteConjoint());
        btnRafraichir.addActionListener(e -> loadData());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                txtNumPension.setText(tableModel.getValueAt(row, 0).toString());
                txtNumPension.setEditable(false);
                txtNomConjoint.setText(tableModel.getValueAt(row, 1).toString());
                txtPrenomConjoint.setText(tableModel.getValueAt(row, 2).toString());
                txtMontant.setText(tableModel.getValueAt(row, 3).toString().replace(" Ar", "").replace(" ", "").replace(",", "."));
            }
        });

        loadData();
    }

    private void clearForm() {
        txtNumPension.setText("");
        txtNumPension.setEditable(true);
        txtNomConjoint.setText("");
        txtPrenomConjoint.setText("");
        txtMontant.setText("");
        table.clearSelection();
    }

    public void loadData() {
        tableModel.setRowCount(0);
        List<Conjoint> conjoints = conjointService.getAllConjoints();
        for (Conjoint c : conjoints) {
            tableModel.addRow(new Object[]{
                    c.getNumPension(),
                    c.getNomConjoint(),
                    c.getPrenomConjoint(),
                    c.getMontant() != null ? currencyFormatter.format(c.getMontant()) + " Ar" : "0 Ar"
            });
        }
    }

    private void saveConjoint() {
        String numPension = txtNumPension.getText().trim();
        String nom = txtNomConjoint.getText().trim();
        String prenom = txtPrenomConjoint.getText().trim();
        String montantStr = txtMontant.getText().trim();

        if (numPension.isEmpty() || nom.isEmpty() || prenom.isEmpty() || montantStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs.", "Erreur Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal montant;
        try {
            montant = new BigDecimal(montantStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Montant invalide.", "Erreur Format", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Conjoint conjoint = Conjoint.builder()
                .numPension(numPension)
                .nomConjoint(nom)
                .prenomConjoint(prenom)
                .montant(montant)
                .build();

        try {
            conjointService.saveConjoint(conjoint);
            JOptionPane.showMessageDialog(this, "Pension conjoint enregistrée avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur lors de l'enregistrement : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteConjoint() {
        String numPension = txtNumPension.getText().trim();
        if (numPension.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une pension conjoint à supprimer.", "Information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Êtes-vous sûr de vouloir supprimer la pension conjoint " + numPension + " ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                conjointService.deleteConjoint(numPension);
                JOptionPane.showMessageDialog(this, "Pension conjoint supprimée avec succès.", "Succès", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur lors de la suppression : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
