package fr.creditflow.contrat.domain;

import java.math.BigDecimal;

public record Echeance(
        int numero,
        BigDecimal mensualite,
        BigDecimal interets,
        BigDecimal capital,
        BigDecimal restantDu) {
}
