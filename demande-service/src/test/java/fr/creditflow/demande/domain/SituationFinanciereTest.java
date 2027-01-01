package fr.creditflow.demande.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class SituationFinanciereTest {

    @Test
    void accepteUnClientSansCharges() {
        var situation = new SituationFinanciere(new BigDecimal("2000"), BigDecimal.ZERO);

        assertThat(situation.revenusMensuels()).isEqualByComparingTo("2000");
    }

    @Test
    void refuseDesRevenusNuls() {
        assertThatThrownBy(() -> new SituationFinanciere(BigDecimal.ZERO, BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("revenus");
    }

    @Test
    void refuseDesChargesNegatives() {
        assertThatThrownBy(() -> new SituationFinanciere(
                new BigDecimal("2000"), new BigDecimal("-1")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("charges");
    }
}
