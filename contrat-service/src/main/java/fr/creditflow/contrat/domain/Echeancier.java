package fr.creditflow.contrat.domain;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

final class Echeancier {

    private Echeancier() {
    }

    static List<Echeance> calculer(
            BigDecimal montant, int dureeEnMois, BigDecimal tauxAnnuel, BigDecimal mensualite) {
        BigDecimal tauxMensuel = tauxAnnuel.divide(BigDecimal.valueOf(1200), MathContext.DECIMAL128);
        BigDecimal restantDu = montant;
        List<Echeance> echeances = new ArrayList<>();

        for (int numero = 1; numero <= dureeEnMois; numero++) {
            BigDecimal interets = restantDu.multiply(tauxMensuel).setScale(2, RoundingMode.HALF_UP);
            boolean derniere = numero == dureeEnMois;
            BigDecimal capital = (derniere
                    ? restantDu
                    : mensualite.subtract(interets)).setScale(2, RoundingMode.HALF_UP);

            restantDu = restantDu.subtract(capital).setScale(2, RoundingMode.HALF_UP);
            echeances.add(new Echeance(numero, capital.add(interets), interets, capital, restantDu));
        }
        return List.copyOf(echeances);
    }
}
