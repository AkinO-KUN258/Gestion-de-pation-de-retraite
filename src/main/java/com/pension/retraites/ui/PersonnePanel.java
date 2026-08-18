package com.pension.retraites.ui;

import com.pension.retraites.model.Personne;
import com.pension.retraites.model.Tarif;
import com.pension.retraites.service.PersonneService;
import com.pension.retraites.service.TarifService;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class PersonnePanel extends JPanel {

    private final PersonneService personneService;
    private final TarifService tarifService;

    private final JTable table;
    private final DefaultTableModel tableModel;

    // Champs Formulaire
    private final JTextField txtIm = new JTextField(12);
    private final JTextField txtNom = new JTextField(12);
    private final JTextField txtPrenoms = new JTextField(12);
    private final JTextField txtDateNais = new JTextField(12); // Format YYYY-MM-DD
    private final JComboBox<String> comboDiplome = new JComboBox<>();
    private final JTextField txtContact = new JTextField(12);
    private final JComboBox<String> comboStatut = new JComboBox<>(new String[]{"Vivant", "Décédé"});
    private final JComboBox<String> comboSituation = new JComboBox<>(new String[]{"marié(e)", "divorcé(e)", "veuf(ve)", "célibataire"});
    private final JTextField txtNomConjoint = new JTextField(12);
    private final JTextField txtPrenomConjoint = new JTextField(12);

    // Barre de recherche et filtres
    private final JTextField txtSearch = new JTextField(15);
    private final JComboBox<String> comboFilterStatut = new JComboBox<>(new String[]{"Tous", "Vivant", "Décédé"});
    private final JLabel lblEffectifTotal = new JLabel("Effectif total : 0");

    // Boutons
    private final JButton btnNouveau = new JButton("Nouveau");
    private final JButton btnEnregistrer = new JButton("Enregistrer");
    private final JButton btnSupprimer = new JButton("Supprimer");
    private final JButton btnRafraichir = new JButton("Rafraîchir");

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public PersonnePanel(PersonneService personneService, TarifService tarifService) {
        this.personneService = personneService;
        this.tarifService = tarifService;

        setLayout(new BorderLayout(10, 10));

        // 1. Panel de recherche et statistiques (HAUT)
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
        topPanel.setBorder(BorderFactory.createTitledBorder("Recherche & Filtres"));

        topPanel.add(new JLabel("Recherche (IM / Nom) :"));
        topPanel.add(txtSearch);

        topPanel.add(new JLabel("Statut :"));
        topPanel.add(comboFilterStatut);

        lblEffectifTotal.setFont(lblEffectifTotal.getFont().deriveFont(Font.BOLD, 13f));
        lblEffectifTotal.setForeground(new Color(41, 128, 185));
        topPanel.add(Box.createHorizontalStrut(20));
        topPanel.add(lblEffectifTotal);

        add(topPanel, BorderLayout.NORTH);

        // 2. Formulaire (GAUCHE / OUEST)
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Informations Retraité"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 5, 4, 5);
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        addFormField(formPanel, gbc, row++, "IM :", txtIm);
        addFormField(formPanel, gbc, row++, "Nom :", txtNom);
        addFormField(formPanel, gbc, row++, "Prénoms :", txtPrenoms);
        addFormField(formPanel, gbc, row++, "Date Naiss (AAAA-MM-JJ) :", txtDateNais);
        addFormField(formPanel, gbc, row++, "Diplôme :", comboDiplome);
        addFormField(formPanel, gbc, row++, "Contact :", txtContact);
        addFormField(formPanel, gbc, row++, "Statut :", comboStatut);
        addFormField(formPanel, gbc, row++, "Situation :", comboSituation);
        addFormField(formPanel, gbc, row++, "Nom Conjoint :", txtNomConjoint);
        addFormField(formPanel, gbc, row++, "Prénom Conjoint :", txtPrenomConjoint);

        // Panneau Boutons
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        btnPanel.add(btnNouveau);
        btnPanel.add(btnEnregistrer);
        btnPanel.add(btnSupprimer);
        btnPanel.add(btnRafraichir);

        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(btnPanel, gbc);

        add(formPanel, BorderLayout.WEST);

        // 3. Table des Personnes (CENTRE)
        String[] columns = {"IM", "Nom", "Prénoms", "Date Naiss", "Diplôme", "Contact", "Statut", "Situation", "Nom Conjoint", "Prénom Conjoint"};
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
        scrollPane.setBorder(BorderFactory.createTitledBorder("Liste des Retraités"));
        add(scrollPane, BorderLayout.CENTER);

        // Listeners
        btnNouveau.addActionListener(e -> clearForm());
        btnEnregistrer.addActionListener(e -> savePersonne());
        btnSupprimer.addActionListener(e -> deletePersonne());
        btnRafraichir.addActionListener(e -> {
            loadDiplomes();
            loadData();
        });

        // Recherche dynamique via LIKE
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterData(); }
            public void removeUpdate(DocumentEvent e) { filterData(); }
            public void changedUpdate(DocumentEvent e) { filterData(); }
        });

        comboFilterStatut.addActionListener(e -> filterData());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int r = table.getSelectedRow();
                txtIm.setText(tableModel.getValueAt(r, 0).toString());
                txtIm.setEditable(false);
                txtNom.setText(tableModel.getValueAt(r, 1).toString());
                txtPrenoms.setText(tableModel.getValueAt(r, 2).toString());
                txtDateNais.setText(tableModel.getValueAt(r, 3) != null ? tableModel.getValueAt(r, 3).toString() : "");
                comboDiplome.setSelectedItem(tableModel.getValueAt(r, 4));
                txtContact.setText(tableModel.getValueAt(r, 5) != null ? tableModel.getValueAt(r, 5).toString() : "");
                comboStatut.setSelectedItem(tableModel.getValueAt(r, 6));
                comboSituation.setSelectedItem(tableModel.getValueAt(r, 7));
                txtNomConjoint.setText(tableModel.getValueAt(r, 8) != null ? tableModel.getValueAt(r, 8).toString() : "");
                txtPrenomConjoint.setText(tableModel.getValueAt(r, 9) != null ? tableModel.getValueAt(r, 9).toString() : "");
            }
        });

        loadDiplomes();
        loadData();
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int y, String label, Component comp) {
        gbc.gridx = 0; gbc.gridy = y;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        panel.add(comp, gbc);
    }

    public void loadDiplomes() {
        comboDiplome.removeAllItems();
        List<Tarif> tarifs = tarifService.getAllTarifs();
        for (Tarif t : tarifs) {
            comboDiplome.addItem(t.getDiplome());
        }
    }

    private void clearForm() {
        txtIm.setText("");
        txtIm.setEditable(true);
        txtNom.setText("");
        txtPrenoms.setText("");
        txtDateNais.setText("");
        txtContact.setText("");
        txtNomConjoint.setText("");
        txtPrenomConjoint.setText("");
        comboStatut.setSelectedIndex(0);
        comboSituation.setSelectedIndex(0);
        table.clearSelection();
    }

    private void loadData() {
        filterData();
    }

    private void filterData() {
        String searchKeyword = txtSearch.getText().trim();
        String selectedStatutFilter = (String) comboFilterStatut.getSelectedItem();

        Boolean statutFilter = null;
        if ("Vivant".equals(selectedStatutFilter)) {
            statutFilter = true;
        } else if ("Décédé".equals(selectedStatutFilter)) {
            statutFilter = false;
        }

        List<Personne> list = personneService.searchAndFilter(searchKeyword, statutFilter);

        tableModel.setRowCount(0);
        for (Personne p : list) {
            tableModel.addRow(new Object[]{
                    p.getIm(),
                    p.getNom(),
                    p.getPrenoms(),
                    p.getDatenais() != null ? p.getDatenais().toString() : "",
                    p.getDiplome(),
                    p.getContact(),
                    Boolean.TRUE.equals(p.getStatut()) ? "Vivant" : "Décédé",
                    p.getSituation(),
                    p.getNomConjoint(),
                    p.getPrenomConjoint()
            });
        }

        // Mettre à jour l'effectif total
        int totalCount = list.size();
        lblEffectifTotal.setText("Effectif total : " + totalCount + " pensionnaire(s)");
    }

    private void savePersonne() {
        String im = txtIm.getText().trim();
        String nom = txtNom.getText().trim();
        String prenoms = txtPrenoms.getText().trim();
        String dateNaisStr = txtDateNais.getText().trim();
        String diplome = (String) comboDiplome.getSelectedItem();
        String contact = txtContact.getText().trim();
        boolean statut = "Vivant".equals(comboStatut.getSelectedItem());
        String situation = (String) comboSituation.getSelectedItem();
        String nomConj = txtNomConjoint.getText().trim();
        String prenomConj = txtPrenomConjoint.getText().trim();

        if (im.isEmpty() || nom.isEmpty() || prenoms.isEmpty() || dateNaisStr.isEmpty() || diplome == null) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir les champs obligatoires (IM, Nom, Prénoms, Date Naiss, Diplôme).", "Erreur Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate dateNais;
        try {
            dateNais = LocalDate.parse(dateNaisStr, dateFormatter);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Format de date invalide. Utilisez le format AAAA-MM-JJ (ex: 1955-06-15).", "Erreur Date", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Personne personne = Personne.builder()
                .im(im)
                .nom(nom)
                .prenoms(prenoms)
                .datenais(dateNais)
                .diplome(diplome)
                .contact(contact)
                .statut(statut)
                .situation(situation)
                .nomConjoint(nomConj)
                .prenomConjoint(prenomConj)
                .build();

        try {
            personneService.saveOrUpdatePersonne(personne);
            if (!statut) {
                JOptionPane.showMessageDialog(this, "Enregistrement réussi ! Règle décès appliquée : la pension réversible (40%) a été générée pour le conjoint.", "Information Règle Métier", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Pensionnaire enregistré avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
            }
            clearForm();
            filterData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur lors de l'enregistrement : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deletePersonne() {
        String im = txtIm.getText().trim();
        if (im.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une personne à supprimer.", "Information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Êtes-vous sûr de vouloir supprimer la personne IM: " + im + " ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                personneService.deletePersonne(im);
                JOptionPane.showMessageDialog(this, "Pensionnaire supprimé avec succès.", "Succès", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                filterData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur lors de la suppression : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
