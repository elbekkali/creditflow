package fr.creditflow.scoring.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record TauxEndettement(BigDecimal pourcentage) {

    public static TauxEndettement calculer(
            BigDecimal revenus, BigDecimal charges, BigDecimal mensualite) {
        if (revenus == null || revenus.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Les revenus doivent être positifs");
        }
        BigDecimal taux = charges.add(mensualite)
                .multiply(BigDecimal.valueOf(100))
                .divide(revenus, 2, RoundingMode.HALF_UP);
        return new TauxEndettement(taux);
    }
}
