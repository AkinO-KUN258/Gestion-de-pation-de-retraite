package com.pension.retraites.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payer {
    private Integer id;
    private String im;
    private String numTarif;
    private LocalDate datePaiement;
}
