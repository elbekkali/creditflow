package fr.creditflow.demande.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class SimulationTest {

    @Test
    void calculeLaMensualiteEtLeCoutTotal() {
        Simulation simulation = Simulation.calculer(
                new BigDecimal("10000"), 48, new BigDecimal("5"));

        assertThat(simulation.mensualite()).isEqualByComparingTo("230.29");
        assertThat(simulation.coutTotal()).isEqualByComparingTo("1053.92");
    }

    @Test
    void unCreditATauxZeroNeCouteRien() {
        Simulation simulation = Simulation.calculer(
                new BigDecimal("1200"), 12, BigDecimal.ZERO);

        assertThat(simulation.mensualite()).isEqualByComparingTo("100");
        assertThat(simulation.coutTotal()).isEqualByComparingTo("0");
    }

    @Test
    void refuseUneDureeNulle() {
        assertThatThrownBy(() -> Simulation.calculer(
                new BigDecimal("1200"), 0, new BigDecimal("5")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("durée");
    }

    @Test
    void refuseUnMontantNul() {
        assertThatThrownBy(() -> Simulation.calculer(
                BigDecimal.ZERO, 12, new BigDecimal("5")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("montant");
    }

    @Test
    void refuseUnTauxNegatif() {
        assertThatThrownBy(() -> Simulation.calculer(
                new BigDecimal("1200"), 12, new BigDecimal("-1")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("taux");
    }
}
