package com.pension.retraites.service;

import com.pension.retraites.dao.ConjointDao;
import com.pension.retraites.model.Conjoint;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ConjointService {

    private final ConjointDao conjointDao;

    public ConjointService(ConjointDao conjointDao) {
        this.conjointDao = conjointDao;
    }

    public List<Conjoint> getAllConjoints() {
        return conjointDao.findAll();
    }

    public Optional<Conjoint> getConjointById(String numPension) {
        return conjointDao.findById(numPension);
    }

    public void saveConjoint(Conjoint conjoint) {
        if (conjointDao.existsById(conjoint.getNumPension())) {
            conjointDao.update(conjoint);
        } else {
            conjointDao.save(conjoint);
        }
    }

    public void deleteConjoint(String numPension) {
        conjointDao.delete(numPension);
    }
}
