package com.pension.retraites.service;

import com.pension.retraites.dao.TarifDao;
import com.pension.retraites.model.Tarif;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TarifService {

    private final TarifDao tarifDao;

    public TarifService(TarifDao tarifDao) {
        this.tarifDao = tarifDao;
    }

    public List<Tarif> getAllTarifs() {
        return tarifDao.findAll();
    }

    public Optional<Tarif> getTarifById(String numTarif) {
        return tarifDao.findById(numTarif);
    }

    public Optional<Tarif> getTarifByDiplome(String diplome) {
        return tarifDao.findByDiplome(diplome);
    }

    public void saveTarif(Tarif tarif) {
        if (tarifDao.findById(tarif.getNumTarif()).isPresent()) {
            tarifDao.update(tarif);
        } else {
            tarifDao.save(tarif);
        }
    }

    public void deleteTarif(String numTarif) {
        tarifDao.delete(numTarif);
    }
}
