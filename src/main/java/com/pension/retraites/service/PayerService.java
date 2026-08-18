package com.pension.retraites.service;

import com.pension.retraites.dao.PayerDao;
import com.pension.retraites.model.Payer;
import com.pension.retraites.model.PayerDetail;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class PayerService {

    private final PayerDao payerDao;

    public PayerService(PayerDao payerDao) {
        this.payerDao = payerDao;
    }

    public List<Payer> getAllPayers() {
        return payerDao.findAll();
    }

    public List<PayerDetail> getAllPayerDetails() {
        return payerDao.findAllDetails();
    }

    public Optional<PayerDetail> getPayerDetailById(Integer id) {
        return payerDao.findDetailById(id);
    }

    public List<PayerDetail> getPayersBetweenDates(LocalDate startDate, LocalDate endDate) {
        return payerDao.findBetweenDates(startDate, endDate);
    }

    public void savePayer(Payer payer) {
        if (payer.getId() != null && payer.getId() > 0) {
            payerDao.update(payer);
        } else {
            payerDao.save(payer);
        }
    }

    public void deletePayer(Integer id) {
        payerDao.delete(id);
    }
}
