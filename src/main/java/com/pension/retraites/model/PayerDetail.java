package com.pension.retraites.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayerDetail {
    private Integer id;
    private String im;
    private String nom;
    private String prenoms;
    private String numTarif;
    private String diplome;
    private String categorie;
    private BigDecimal montant;
    private LocalDate datePaiement;
}
