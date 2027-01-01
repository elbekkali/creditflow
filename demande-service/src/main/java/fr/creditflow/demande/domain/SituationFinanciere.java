package fr.creditflow.demande.domain;

import java.math.BigDecimal;

public record SituationFinanciere(BigDecimal revenusMensuels, BigDecimal chargesMensuelles) {

    public SituationFinanciere {
        if (revenusMensuels.signum() <= 0) {
            throw new IllegalArgumentException("Les revenus doivent être supérieurs à 0");
        }
        if (chargesMensuelles.signum() < 0) {
            throw new IllegalArgumentException("Les charges doivent être supérieures ou égales à 0");
        }
    }
}
