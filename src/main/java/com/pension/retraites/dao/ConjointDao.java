package com.pension.retraites.dao;

import com.pension.retraites.model.Conjoint;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ConjointDao {

    private final JdbcTemplate jdbcTemplate;

    public ConjointDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Conjoint> rowMapper = (rs, rowNum) -> Conjoint.builder()
            .numPension(rs.getString("num_pension"))
            .nomConjoint(rs.getString("nom_conjoint"))
            .prenomConjoint(rs.getString("prenom_conjoint"))
            .montant(rs.getBigDecimal("montant"))
            .build();

    public List<Conjoint> findAll() {
        String sql = "SELECT num_pension, nom_conjoint, prenom_conjoint, montant FROM CONJOINT ORDER BY num_pension";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public Optional<Conjoint> findById(String numPension) {
        String sql = "SELECT num_pension, nom_conjoint, prenom_conjoint, montant FROM CONJOINT WHERE num_pension = ?";
        List<Conjoint> results = jdbcTemplate.query(sql, rowMapper, numPension);
        return results.stream().findFirst();
    }

    public boolean existsById(String numPension) {
        String sql = "SELECT COUNT(*) FROM CONJOINT WHERE num_pension = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, numPension);
        return count != null && count > 0;
    }

    public int save(Conjoint conjoint) {
        String sql = "INSERT INTO CONJOINT (num_pension, nom_conjoint, prenom_conjoint, montant) VALUES (?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                conjoint.getNumPension(),
                conjoint.getNomConjoint(),
                conjoint.getPrenomConjoint(),
                conjoint.getMontant()
        );
    }

    public int update(Conjoint conjoint) {
        String sql = "UPDATE CONJOINT SET nom_conjoint = ?, prenom_conjoint = ?, montant = ? WHERE num_pension = ?";
        return jdbcTemplate.update(sql,
                conjoint.getNomConjoint(),
                conjoint.getPrenomConjoint(),
                conjoint.getMontant(),
                conjoint.getNumPension()
        );
    }

    public int delete(String numPension) {
        String sql = "DELETE FROM CONJOINT WHERE num_pension = ?";
        return jdbcTemplate.update(sql, numPension);
    }
}
