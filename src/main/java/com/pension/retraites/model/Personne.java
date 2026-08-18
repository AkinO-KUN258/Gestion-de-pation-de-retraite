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
public class Personne {
    private String im;
    private String nom;
    private String prenoms;
    private LocalDate datenais;
    private String diplome;
    private String contact;
    private Boolean statut; // true = vivant, false = décédé
    private String situation; // marié(e), divorcé(e), veuf(ve), etc.
    private String nomConjoint;
    private String prenomConjoint;
}
