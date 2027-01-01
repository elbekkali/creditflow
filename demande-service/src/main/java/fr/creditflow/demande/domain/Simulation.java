package fr.creditflow.demande.domain;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public record Simulation(
        BigDecimal montant,
        int dureeEnMois,
        BigDecimal tauxAnnuel,
        BigDecimal mensualite,
        BigDecimal coutTotal) {

    public static Simulation calculer(BigDecimal montant, int dureeEnMois, BigDecimal tauxAnnuel) {
        if (dureeEnMois <= 0) {
            throw new IllegalArgumentException("La durée doit être supérieure à 0");
        }

        if (montant.signum() <= 0) {
            throw new IllegalArgumentException("Le montant doit être supérieur à 0");
        }
        if (tauxAnnuel.signum() < 0) {
            throw new IllegalArgumentException("Le taux doit être supérieur ou égal à 0");
        }


        BigDecimal duree = BigDecimal.valueOf(dureeEnMois);
        BigDecimal mensualite;

        if (tauxAnnuel.signum() == 0) {
            mensualite = montant.divide(duree, 2, RoundingMode.HALF_UP);
        } else {
            BigDecimal tauxMensuel = tauxAnnuel.divide(BigDecimal.valueOf(1200), MathContext.DECIMAL128);
            BigDecimal puissance = BigDecimal.ONE.add(tauxMensuel).pow(-dureeEnMois, MathContext.DECIMAL128);
            mensualite = montant.multiply(tauxMensuel)
                    .divide(BigDecimal.ONE.subtract(puissance), 2, RoundingMode.HALF_UP);
        }

        BigDecimal coutTotal = mensualite.multiply(duree).subtract(montant).setScale(2, RoundingMode.HALF_UP);

        return new Simulation(montant, dureeEnMois, tauxAnnuel, mensualite, coutTotal);
    }
}