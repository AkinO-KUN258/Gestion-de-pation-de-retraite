package com.pension.retraites.ui;

import com.pension.retraites.model.Payer;
import com.pension.retraites.model.PayerDetail;
import com.pension.retraites.model.Personne;
import com.pension.retraites.model.Tarif;
import com.pension.retraites.service.PayerService;
import com.pension.retraites.service.PdfGeneratorService;
import com.pension.retraites.service.PersonneService;
import com.pension.retraites.service.TarifService;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Component
public class PayerPanel extends JPanel {

    private final PayerService payerService;
    private final PersonneService personneService;
    private final TarifService tarifService;
    private final PdfGeneratorService pdfGeneratorService;

    private final JTable table;
    private final DefaultTableModel tableModel;

    // Formulaire
    private Integer selectedPayerId = null;
    private final JComboBox<String> comboPersonne = new JComboBox<>();
    private final JComboBox<String> comboTarif = new JComboBox<>();
    private final JTextField txtDatePaiement = new JTextField(12);

    // Filtre par Date
    private final JTextField txtDateDebut = new JTextField(10);
    private final JTextField txtDateFin = new JTextField(10);
    private final JButton btnFiltrerDate = new JButton("Filtrer par Dates");
    private final JButton btnReinitialiserFiltre = new JButton("Réinitialiser");

    // Action buttons
    private final JButton btnNouveau = new JButton("Nouveau");
    private final JButton btnEnregistrer = new JButton("Enregistrer");
    private final JButton btnSupprimer = new JButton("Supprimer");
    private final JButton btnImprimerPdf = new JButton("Générer Reçu PDF 📄");

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final DecimalFormat currencyFormatter;

    public PayerPanel(PayerService payerService, PersonneService personneService, TarifService tarifService, PdfGeneratorService pdfGeneratorService) {
        this.payerService = payerService;
        this.personneService = personneService;
        this.tarifService = tarifService;
        this.pdfGeneratorService = pdfGeneratorService;

        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.FRENCH);
        symbols.setGroupingSeparator(' ');
        currencyFormatter = new DecimalFormat("#,###.00", symbols);

        setLayout(new BorderLayout(10, 10));

        // 1. TOP PANEL: Date Range Filter
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filtrer les Paiements entre deux dates"));

        filterPanel.add(new JLabel("Date Début (AAAA-MM-JJ) :"));
        filterPanel.add(txtDateDebut);

        filterPanel.add(new JLabel("Date Fin (AAAA-MM-JJ) :"));
        filterPanel.add(txtDateFin);

        filterPanel.add(btnFiltrerDate);
        filterPanel.add(btnReinitialiserFiltre);

        add(filterPanel, BorderLayout.NORTH);

        // 2. WEST PANEL: Form & Actions
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Nouveau Règlement de Pension"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Pensionnaire (IM - Nom) :"), gbc);
        gbc.gridx = 1;
        formPanel.add(comboPersonne, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Tarif (Diplôme - Montant) :"), gbc);
        gbc.gridx = 1;
        formPanel.add(comboTarif, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Date Paiement (AAAA-MM-JJ) :"), gbc);
        gbc.gridx = 1;
        txtDatePaiement.setText(LocalDate.now().toString());
        formPanel.add(txtDatePaiement, gbc);

        // Buttons Grid
        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 5, 5));
        btnGrid.add(btnNouveau);
        btnGrid.add(btnEnregistrer);
        btnGrid.add(btnSupprimer);

        btnImprimerPdf.setBackground(new Color(46, 139, 87));
        btnImprimerPdf.setForeground(Color.WHITE);
        btnImprimerPdf.setFont(btnImprimerPdf.getFont().deriveFont(Font.BOLD));
        btnGrid.add(btnImprimerPdf);

        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(btnGrid, gbc);

        add(formPanel, BorderLayout.WEST);

        // 3. CENTER PANEL: Table of Payments
        String[] columns = {"ID", "IM", "Nom", "Prénoms", "Diplôme", "Catégorie", "Montant (Ar)", "Date Paiement"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Historique des Pensions Payées"));
        add(scrollPane, BorderLayout.CENTER);

        // Event Listeners
        btnNouveau.addActionListener(e -> clearForm());
        btnEnregistrer.addActionListener(e -> savePayer());
        btnSupprimer.addActionListener(e -> deletePayer());
        btnImprimerPdf.addActionListener(e -> generatePdfReceipt());

        btnFiltrerDate.addActionListener(e -> filterByDate());
        btnReinitialiserFiltre.addActionListener(e -> {
            txtDateDebut.setText("");
            txtDateFin.setText("");
            loadData();
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int r = table.getSelectedRow();
                selectedPayerId = (Integer) tableModel.getValueAt(r, 0);
                String im = (String) tableModel.getValueAt(r, 1);
                txtDatePaiement.setText(tableModel.getValueAt(r, 7).toString());

                // Sélectionner dans la combo personne
                for (int i = 0; i < comboPersonne.getItemCount(); i++) {
                    if (comboPersonne.getItemAt(i).startsWith(im + " -")) {
                        comboPersonne.setSelectedIndex(i);
                        break;
                    }
                }
            }
        });

        // Auto selection of Tarif based on Personne choice
        comboPersonne.addActionListener(e -> autoSelectTarifForSelectedPersonne());

        refreshCombos();
        loadData();
    }

    public void refreshCombos() {
        comboPersonne.removeAllItems();
        List<Personne> personnes = personneService.getAllPersonnes();
        for (Personne p : personnes) {
            comboPersonne.addItem(p.getIm() + " - " + p.getNom() + " " + p.getPrenoms());
        }

        comboTarif.removeAllItems();
        List<Tarif> tarifs = tarifService.getAllTarifs();
        for (Tarif t : tarifs) {
            comboTarif.addItem(t.getNumTarif() + " - " + t.getDiplome() + " (" + t.getMontant() + " Ar)");
        }
    }

    private void autoSelectTarifForSelectedPersonne() {
        String selectedPerson = (String) comboPersonne.getSelectedItem();
        if (selectedPerson != null) {
            String im = selectedPerson.split(" - ")[0];
            personneService.getPersonneByIm(im).ifPresent(p -> {
                for (int i = 0; i < comboTarif.getItemCount(); i++) {
                    if (comboTarif.getItemAt(i).contains(p.getDiplome())) {
                        comboTarif.setSelectedIndex(i);
                        break;
                    }
                }
            });
        }
    }

    private void clearForm() {
        selectedPayerId = null;
        txtDatePaiement.setText(LocalDate.now().toString());
        table.clearSelection();
    }

    public void loadData() {
        List<PayerDetail> details = payerService.getAllPayerDetails();
        populateTable(details);
    }

    private void filterByDate() {
        String dateDebStr = txtDateDebut.getText().trim();
        String dateFinStr = txtDateFin.getText().trim();

        LocalDate startDate = null;
        LocalDate endDate = null;

        try {
            if (!dateDebStr.isEmpty()) {
                startDate = LocalDate.parse(dateDebStr, dateFormatter);
            }
            if (!dateFinStr.isEmpty()) {
                endDate = LocalDate.parse(dateFinStr, dateFormatter);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Format de date invalide pour le filtre. Utilisez AAAA-MM-JJ.", "Erreur Date", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<PayerDetail> details = payerService.getPayersBetweenDates(startDate, endDate);
        populateTable(details);
    }

    private void populateTable(List<PayerDetail> list) {
        tableModel.setRowCount(0);
        for (PayerDetail d : list) {
            tableModel.addRow(new Object[]{
                    d.getId(),
                    d.getIm(),
                    d.getNom(),
                    d.getPrenoms(),
                    d.getDiplome(),
                    d.getCategorie(),
                    d.getMontant() != null ? currencyFormatter.format(d.getMontant()) + " Ar" : "0 Ar",
                    d.getDatePaiement() != null ? d.getDatePaiement().toString() : ""
            });
        }
    }

    private void savePayer() {
        String selectedPersonItem = (String) comboPersonne.getSelectedItem();
        String selectedTarifItem = (String) comboTarif.getSelectedItem();
        String datePaiementStr = txtDatePaiement.getText().trim();

        if (selectedPersonItem == null || selectedTarifItem == null || datePaiementStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un pensionnaire, un tarif et fournir la date.", "Erreur Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String im = selectedPersonItem.split(" - ")[0];
        String numTarif = selectedTarifItem.split(" - ")[0];

        LocalDate datePaiement;
        try {
            datePaiement = LocalDate.parse(datePaiementStr, dateFormatter);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Date de paiement invalide (AAAA-MM-JJ).", "Erreur Date", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Payer payer = Payer.builder()
                .id(selectedPayerId)
                .im(im)
                .numTarif(numTarif)
                .datePaiement(datePaiement)
                .build();

        try {
            payerService.savePayer(payer);
            JOptionPane.showMessageDialog(this, "Paiement enregistré avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur lors de l'enregistrement du paiement : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deletePayer() {
        if (selectedPayerId == null) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un paiement dans le tableau à supprimer.", "Information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Êtes-vous sûr de vouloir supprimer le paiement ID: " + selectedPayerId + " ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                payerService.deletePayer(selectedPayerId);
                JOptionPane.showMessageDialog(this, "Paiement supprimé avec succès.", "Succès", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur lors de la suppression : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void generatePdfReceipt() {
        if (selectedPayerId == null) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un paiement dans la liste pour générer le reçu PDF.", "Avertissement", JOptionPane.WARNING_MESSAGE);
            return;
        }

        payerService.getPayerDetailById(selectedPayerId).ifPresentOrElse(detail -> {
            try {
                byte[] pdfBytes = pdfGeneratorService.generateReceiptPdf(detail);

                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("Enregistrer le Reçu de Pension PDF");
                fileChooser.setSelectedFile(new File("Recu_Pension_" + detail.getIm() + "_" + detail.getId() + ".pdf"));

                int userSelection = fileChooser.showSaveDialog(this);
                if (userSelection == JFileChooser.APPROVE_OPTION) {
                    File fileToSave = fileChooser.getSelectedFile();
                    try (FileOutputStream fos = new FileOutputStream(fileToSave)) {
                        fos.write(pdfBytes);
                    }

                    JOptionPane.showMessageDialog(this, "Reçu PDF généré et enregistré avec succès à :\n" + fileToSave.getAbsolutePath(), "Succès PDF", JOptionPane.INFORMATION_MESSAGE);

                    // Tenter d'ouvrir le fichier PDF généré avec le lecteur système
                    if (Desktop.isDesktopSupported()) {
                        Desktop.getDesktop().open(fileToSave);
                    }
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur lors de la génération du reçu PDF : " + ex.getMessage(), "Erreur PDF", JOptionPane.ERROR_MESSAGE);
            }
        }, () -> JOptionPane.showMessageDialog(this, "Détails du paiement introuvables.", "Erreur", JOptionPane.ERROR_MESSAGE));
    }
}
