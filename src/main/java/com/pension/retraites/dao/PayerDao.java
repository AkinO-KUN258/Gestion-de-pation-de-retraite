package com.pension.retraites.dao;

import com.pension.retraites.model.Payer;
import com.pension.retraites.model.PayerDetail;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class PayerDao {

    private final JdbcTemplate jdbcTemplate;

    public PayerDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Payer> rowMapper = (rs, rowNum) -> Payer.builder()
            .id(rs.getInt("id"))
            .im(rs.getString("im"))
            .numTarif(rs.getString("num_tarif"))
            .datePaiement(rs.getDate("date_paiement") != null ? rs.getDate("date_paiement").toLocalDate() : null)
            .build();

    private final RowMapper<PayerDetail> detailRowMapper = (rs, rowNum) -> PayerDetail.builder()
            .id(rs.getInt("id"))
            .im(rs.getString("im"))
            .nom(rs.getString("nom"))
            .prenoms(rs.getString("prenoms"))
            .numTarif(rs.getString("num_tarif"))
            .diplome(rs.getString("diplome"))
            .categorie(rs.getString("categorie"))
            .montant(rs.getBigDecimal("montant"))
            .datePaiement(rs.getDate("date_paiement") != null ? rs.getDate("date_paiement").toLocalDate() : null)
            .build();

    public List<Payer> findAll() {
        String sql = "SELECT id, im, num_tarif, date_paiement FROM PAYER ORDER BY date_paiement DESC, id DESC";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public List<PayerDetail> findAllDetails() {
        String sql = """
            SELECT p.id, p.im, pers.nom, pers.prenoms, p.num_tarif, t.diplome, t.categorie, t.montant, p.date_paiement
            FROM PAYER p
            JOIN PERSONNE pers ON p.im = pers.im
            JOIN TARIF t ON p.num_tarif = t.num_tarif
            ORDER BY p.date_paiement DESC, p.id DESC
        """;
        return jdbcTemplate.query(sql, detailRowMapper);
    }

    public Optional<PayerDetail> findDetailById(Integer id) {
        String sql = """
            SELECT p.id, p.im, pers.nom, pers.prenoms, p.num_tarif, t.diplome, t.categorie, t.montant, p.date_paiement
            FROM PAYER p
            JOIN PERSONNE pers ON p.im = pers.im
            JOIN TARIF t ON p.num_tarif = t.num_tarif
            WHERE p.id = ?
        """;
        List<PayerDetail> results = jdbcTemplate.query(sql, detailRowMapper, id);
        return results.stream().findFirst();
    }

    public List<PayerDetail> findBetweenDates(LocalDate startDate, LocalDate endDate) {
        StringBuilder sql = new StringBuilder("""
            SELECT p.id, p.im, pers.nom, pers.prenoms, p.num_tarif, t.diplome, t.categorie, t.montant, p.date_paiement
            FROM PAYER p
            JOIN PERSONNE pers ON p.im = pers.im
            JOIN TARIF t ON p.num_tarif = t.num_tarif
            WHERE 1=1 
        """);
        List<Object> params = new ArrayList<>();

        if (startDate != null) {
            sql.append("AND p.date_paiement >= ? ");
            params.add(Date.valueOf(startDate));
        }
        if (endDate != null) {
            sql.append("AND p.date_paiement <= ? ");
            params.add(Date.valueOf(endDate));
        }

        sql.append("ORDER BY p.date_paiement DESC, p.id DESC");
        return jdbcTemplate.query(sql.toString(), detailRowMapper, params.toArray());
    }

    public int save(Payer payer) {
        String sql = "INSERT INTO PAYER (im, num_tarif, date_paiement) VALUES (?, ?, ?)";
        return jdbcTemplate.update(sql,
                payer.getIm(),
                payer.getNumTarif(),
                payer.getDatePaiement() != null ? Date.valueOf(payer.getDatePaiement()) : Date.valueOf(LocalDate.now())
        );
    }

    public int update(Payer payer) {
        String sql = "UPDATE PAYER SET im = ?, num_tarif = ?, date_paiement = ? WHERE id = ?";
        return jdbcTemplate.update(sql,
                payer.getIm(),
                payer.getNumTarif(),
                payer.getDatePaiement() != null ? Date.valueOf(payer.getDatePaiement()) : Date.valueOf(LocalDate.now()),
                payer.getId()
        );
    }

    public int delete(Integer id) {
        String sql = "DELETE FROM PAYER WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }
}
