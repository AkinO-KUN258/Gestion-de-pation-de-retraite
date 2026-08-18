package com.pension.retraites.dao;

import com.pension.retraites.model.Personne;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class PersonneDao {

    private final JdbcTemplate jdbcTemplate;

    public PersonneDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Personne> rowMapper = (rs, rowNum) -> Personne.builder()
            .im(rs.getString("im"))
            .nom(rs.getString("nom"))
            .prenoms(rs.getString("prenoms"))
            .datenais(rs.getDate("datenais") != null ? rs.getDate("datenais").toLocalDate() : null)
            .diplome(rs.getString("diplome"))
            .contact(rs.getString("contact"))
            .statut(rs.getBoolean("statut"))
            .situation(rs.getString("situation"))
            .nomConjoint(rs.getString("nom_conjoint"))
            .prenomConjoint(rs.getString("prenom_conjoint"))
            .build();

    public List<Personne> findAll() {
        String sql = "SELECT im, nom, prenoms, datenais, diplome, contact, statut, situation, nom_conjoint, prenom_conjoint FROM PERSONNE ORDER BY nom, prenoms";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public Optional<Personne> findById(String im) {
        String sql = "SELECT im, nom, prenoms, datenais, diplome, contact, statut, situation, nom_conjoint, prenom_conjoint FROM PERSONNE WHERE im = ?";
        List<Personne> results = jdbcTemplate.query(sql, rowMapper, im);
        return results.stream().findFirst();
    }

    public List<Personne> searchAndFilter(String searchKeyword, Boolean statutFilter) {
        StringBuilder sql = new StringBuilder("SELECT im, nom, prenoms, datenais, diplome, contact, statut, situation, nom_conjoint, prenom_conjoint FROM PERSONNE WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (searchKeyword != null && !searchKeyword.trim().isEmpty()) {
            sql.append("AND (LOWER(im) LIKE LOWER(?) OR LOWER(nom) LIKE LOWER(?)) ");
            String term = "%" + searchKeyword.trim() + "%";
            params.add(term);
            params.add(term);
        }

        if (statutFilter != null) {
            sql.append("AND statut = ? ");
            params.add(statutFilter);
        }

        sql.append("ORDER BY nom, prenoms");
        return jdbcTemplate.query(sql, rowMapper, params.toArray());
    }

    public int countByStatut(Boolean statutFilter) {
        if (statutFilter == null) {
            String sql = "SELECT COUNT(*) FROM PERSONNE";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
            return count != null ? count : 0;
        } else {
            String sql = "SELECT COUNT(*) FROM PERSONNE WHERE statut = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, statutFilter);
            return count != null ? count : 0;
        }
    }

    public int save(Personne p) {
        String sql = "INSERT INTO PERSONNE (im, nom, prenoms, datenais, diplome, contact, statut, situation, nom_conjoint, prenom_conjoint) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                p.getIm(),
                p.getNom(),
                p.getPrenoms(),
                p.getDatenais() != null ? Date.valueOf(p.getDatenais()) : null,
                p.getDiplome(),
                p.getContact(),
                p.getStatut() != null ? p.getStatut() : true,
                p.getSituation(),
                p.getNomConjoint(),
                p.getPrenomConjoint()
        );
    }

    public int update(Personne p) {
        String sql = "UPDATE PERSONNE SET nom = ?, prenoms = ?, datenais = ?, diplome = ?, contact = ?, statut = ?, situation = ?, nom_conjoint = ?, prenom_conjoint = ? WHERE im = ?";
        return jdbcTemplate.update(sql,
                p.getNom(),
                p.getPrenoms(),
                p.getDatenais() != null ? Date.valueOf(p.getDatenais()) : null,
                p.getDiplome(),
                p.getContact(),
                p.getStatut(),
                p.getSituation(),
                p.getNomConjoint(),
                p.getPrenomConjoint(),
                p.getIm()
        );
    }

    public int delete(String im) {
        String sql = "DELETE FROM PERSONNE WHERE im = ?";
        return jdbcTemplate.update(sql, im);
    }
}
