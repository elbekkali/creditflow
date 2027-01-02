package fr.creditflow.contrat.infrastructure.in.rest;

import fr.creditflow.contrat.domain.Echeance;
import java.math.BigDecimal;

public record EcheanceReponse(
        int numero,
        BigDecimal mensualite,
        BigDecimal interets,
        BigDecimal capital,
        BigDecimal restantDu) {

    static EcheanceReponse depuis(Echeance echeance) {
        return new EcheanceReponse(
                echeance.numero(),
                echeance.mensualite(),
                echeance.interets(),
                echeance.capital(),
                echeance.restantDu());
    }
}
