package fr.creditflow.scoring.domain;

import java.math.BigDecimal;

public record ReglesOctroi(BigDecimal seuil, BigDecimal plafond) {

    public ReglesOctroi {
        if (seuil.compareTo(plafond) >= 0) {
            throw new IllegalArgumentException("Le seuil doit être inférieur au plafond");
        }
    }

    public Decision decider(Evaluation evaluation) {
        BigDecimal taux = evaluation.tauxEndettement().pourcentage();
        if (evaluation.ficheAuFicp()) {
            return new Decision(Avis.DEFAVORABLE, "Inscription au FICP", evaluation);
        }
        if (taux.compareTo(seuil) <= 0) {
            return new Decision(Avis.FAVORABLE, "Taux d'endettement acceptable", evaluation);
        }
        if (taux.compareTo(plafond) <= 0) {
            return new Decision(Avis.A_ETUDIER, "Taux d'endettement entre le seuil et le plafond", evaluation);
        }
        return new Decision(Avis.DEFAVORABLE, "Taux d'endettement supérieur au plafond", evaluation);
    }
}
