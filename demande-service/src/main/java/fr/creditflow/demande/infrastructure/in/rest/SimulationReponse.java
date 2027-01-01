package fr.creditflow.demande.infrastructure.in.rest;

import java.math.BigDecimal;

public record SimulationReponse(
        BigDecimal montant,
        int dureeEnMois,
        BigDecimal tauxAnnuel,
        BigDecimal mensualite,
        BigDecimal coutTotal) {
}
