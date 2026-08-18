package com.pension.retraites.dao;

import com.pension.retraites.model.Tarif;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TarifDao {

    private final JdbcTemplate jdbcTemplate;

    public TarifDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Tarif> rowMapper = (rs, rowNum) -> Tarif.builder()
            .numTarif(rs.getString("num_tarif"))
            .diplome(rs.getString("diplome"))
            .categorie(rs.getString("categorie"))
            .montant(rs.getBigDecimal("montant"))
            .build();

    public List<Tarif> findAll() {
        String sql = "SELECT num_tarif, diplome, categorie, montant FROM TARIF ORDER BY num_tarif";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public Optional<Tarif> findById(String numTarif) {
        String sql = "SELECT num_tarif, diplome, categorie, montant FROM TARIF WHERE num_tarif = ?";
        List<Tarif> results = jdbcTemplate.query(sql, rowMapper, numTarif);
        return results.stream().findFirst();
    }

    public Optional<Tarif> findByDiplome(String diplome) {
        String sql = "SELECT num_tarif, diplome, categorie, montant FROM TARIF WHERE LOWER(diplome) = LOWER(?)";
        List<Tarif> results = jdbcTemplate.query(sql, rowMapper, diplome);
        return results.stream().findFirst();
    }

    public int save(Tarif tarif) {
        String sql = "INSERT INTO TARIF (num_tarif, diplome, categorie, montant) VALUES (?, ?, ?, ?)";
        return jdbcTemplate.update(sql, tarif.getNumTarif(), tarif.getDiplome(), tarif.getCategorie(), tarif.getMontant());
    }

    public int update(Tarif tarif) {
        String sql = "UPDATE TARIF SET diplome = ?, categorie = ?, montant = ? WHERE num_tarif = ?";
        return jdbcTemplate.update(sql, tarif.getDiplome(), tarif.getCategorie(), tarif.getMontant(), tarif.getNumTarif());
    }

    public int delete(String numTarif) {
        String sql = "DELETE FROM TARIF WHERE num_tarif = ?";
        return jdbcTemplate.update(sql, numTarif);
    }
}
