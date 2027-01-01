package fr.creditflow.demande.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class DemandeTest {

    private final SituationFinanciere situation =
            new SituationFinanciere(new BigDecimal("2500"), new BigDecimal("600"));

    @Test
    void creeUneDemandeAvecUnIdentifiantUnique() {
        Demande premiere = Demande.creer(new BigDecimal("10000"), 48, situation);
        Demande seconde = Demande.creer(new BigDecimal("10000"), 48, situation);

        assertThat(premiere.id()).isNotNull();
        assertThat(premiere).isNotEqualTo(seconde);
    }

    @Test
    void accepteLeMontantMaximum() {
        Demande demande = Demande.creer(new BigDecimal("100000"), 60, situation);

        assertThat(demande.montant()).isEqualByComparingTo("100000");
    }

    @Test
    void refuseUnMontantAuDessusDuMaximum() {
        assertThatThrownBy(() -> Demande.creer(new BigDecimal("100000.01"), 60, situation))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("montant");
    }

    @Test
    void refuseUnMontantNul() {
        assertThatThrownBy(() -> Demande.creer(BigDecimal.ZERO, 48, situation))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("montant");
    }

    @Test
    void refuseUneDureeNulle() {
        assertThatThrownBy(() -> Demande.creer(new BigDecimal("10000"), 0, situation))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("durée");
    }
}
