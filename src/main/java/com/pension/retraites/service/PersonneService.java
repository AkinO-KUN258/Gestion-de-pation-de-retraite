package com.pension.retraites.service;

import com.pension.retraites.dao.ConjointDao;
import com.pension.retraites.dao.PersonneDao;
import com.pension.retraites.dao.TarifDao;
import com.pension.retraites.model.Conjoint;
import com.pension.retraites.model.Personne;
import com.pension.retraites.model.Tarif;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
public class PersonneService {

    private final PersonneDao personneDao;
    private final TarifDao tarifDao;
    private final ConjointDao conjointDao;

    public PersonneService(PersonneDao personneDao, TarifDao tarifDao, ConjointDao conjointDao) {
        this.personneDao = personneDao;
        this.tarifDao = tarifDao;
        this.conjointDao = conjointDao;
    }

    public List<Personne> getAllPersonnes() {
        return personneDao.findAll();
    }

    public Optional<Personne> getPersonneByIm(String im) {
        return personneDao.findById(im);
    }

    public List<Personne> searchAndFilter(String keyword, Boolean statutFilter) {
        return personneDao.searchAndFilter(keyword, statutFilter);
    }

    public int countByStatut(Boolean statutFilter) {
        return personneDao.countByStatut(statutFilter);
    }

    @Transactional
    public void saveOrUpdatePersonne(Personne personne) {
        Optional<Personne> existing = personneDao.findById(personne.getIm());
        boolean wasLiving = existing.map(Personne::getStatut).orElse(true);

        if (existing.isPresent()) {
            personneDao.update(personne);
        } else {
            personneDao.save(personne);
        }

        // Règle Métier Automatique : si le statut passe à décédé (false)
        if (Boolean.FALSE.equals(personne.getStatut()) && (existing.isEmpty() || wasLiving)) {
            processDeceaseSurvivorPension(personne);
        }
    }

    @Transactional
    public void processDeceaseSurvivorPension(Personne personne) {
        String numPension = "PEN-CONJ-" + personne.getIm();

        // Si la pension conjoint existe déjà, ne pas dupliquer
        if (conjointDao.existsById(numPension)) {
            return;
        }

        // Déterminer le montant du tarif selon le diplôme
        Optional<Tarif> tarifOpt = tarifDao.findByDiplome(personne.getDiplome());
        BigDecimal montantPension = BigDecimal.ZERO;
        if (tarifOpt.isPresent()) {
            BigDecimal montantBase = tarifOpt.get().getMontant();
            // 40% du montant de la pension
            montantPension = montantBase.multiply(new BigDecimal("0.40")).setScale(2, RoundingMode.HALF_UP);
        }

        String nomConj = personne.getNomConjoint();
        String prenomConj = personne.getPrenomConjoint();

        if (nomConj == null || nomConj.trim().isEmpty()) {
            nomConj = personne.getNom();
        }
        if (prenomConj == null || prenomConj.trim().isEmpty()) {
            prenomConj = "(Conjoint de " + personne.getPrenoms() + ")";
        }

        Conjoint conjoint = Conjoint.builder()
                .numPension(numPension)
                .nomConjoint(nomConj)
                .prenomConjoint(prenomConj)
                .montant(montantPension)
                .build();

        conjointDao.save(conjoint);
    }

    public void deletePersonne(String im) {
        personneDao.delete(im);
    }
}
