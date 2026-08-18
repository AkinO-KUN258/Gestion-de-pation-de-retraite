package com.pension.retraites.service;

import org.jfree.data.category.CategoryDataset;
import org.jfree.data.category.DefaultCategoryDataset;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class StatistiqueService {

    private final JdbcTemplate jdbcTemplate;

    public StatistiqueService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public CategoryDataset createMonthlyPensionDataset() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        String sql = """
            SELECT TO_CHAR(p.date_paiement, 'YYYY-MM') AS mois_annee, SUM(t.montant) AS total_montant
            FROM PAYER p
            JOIN TARIF t ON p.num_tarif = t.num_tarif
            GROUP BY TO_CHAR(p.date_paiement, 'YYYY-MM')
            ORDER BY mois_annee ASC
        """;

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
        for (Map<String, Object> row : rows) {
            String moisAnnee = (String) row.get("mois_annee");
            Number totalMontant = (Number) row.get("total_montant");
            dataset.addValue(totalMontant != null ? totalMontant.doubleValue() : 0.0, "Total Pensions (Ar)", moisAnnee);
        }

        return dataset;
    }

    public CategoryDataset createPersonneStatutDataset() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        String sql = """
            SELECT statut, COUNT(*) AS total
            FROM PERSONNE
            GROUP BY statut
        """;

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
        for (Map<String, Object> row : rows) {
            Boolean statut = (Boolean) row.get("statut");
            Number total = (Number) row.get("total");
            String label = Boolean.TRUE.equals(statut) ? "Vivant" : "Décédé";
            dataset.addValue(total != null ? total.intValue() : 0, "Effectif", label);
        }

        return dataset;
    }
}
