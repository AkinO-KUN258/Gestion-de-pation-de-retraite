package com.pension.retraites.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tarif {
    private String numTarif;
    private String diplome;
    private String categorie;
    private BigDecimal montant;
}
