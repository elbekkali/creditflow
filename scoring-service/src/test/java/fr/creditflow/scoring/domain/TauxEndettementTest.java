package fr.creditflow.scoring.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class TauxEndettementTest {

    @Test
    void additionneLesChargesEtLaMensualite() {
        TauxEndettement taux = TauxEndettement.calculer(
                new BigDecimal("2500"), new BigDecimal("600"), new BigDecimal("230.29"));

        assertThat(taux.pourcentage()).isEqualByComparingTo("33.21");
    }

    @Test
    void fonctionneSansAutresCharges() {
        TauxEndettement taux = TauxEndettement.calculer(
                new BigDecimal("2000"), BigDecimal.ZERO, new BigDecimal("500"));

        assertThat(taux.pourcentage()).isEqualByComparingTo("25");
    }

    @Test
    void refuseDesRevenusNuls() {
        assertThatThrownBy(() -> TauxEndettement.calculer(
                BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("500")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("revenus");
    }
}
