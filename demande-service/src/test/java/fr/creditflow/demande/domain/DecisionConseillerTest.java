package fr.creditflow.demande.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class DecisionConseillerTest {

    private final Demande demande = Demande.creer(new BigDecimal("15000"), 60,
            new SituationFinanciere(new BigDecimal("3000"), new BigDecimal("1200")));

    @Test
    void accepteUneDemandeAEtudierSansMotif() {
        mettreAEtude();

        demande.decider(DecisionConseiller.ACCEPTER, null);

        assertThat(demande.statut()).isEqualTo(StatutDemande.ACCEPTEE);
    }

    @Test
    void refuseEtConserveLeMotif() {
        mettreAEtude();

        demande.decider(DecisionConseiller.REFUSER, "Revenus trop irréguliers");

        assertThat(demande.statut()).isEqualTo(StatutDemande.REFUSEE);
        assertThat(demande.motifDecision()).isEqualTo("Revenus trop irréguliers");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void exigeUnMotifPourUnRefus(String motif) {
        mettreAEtude();

        assertThatThrownBy(() -> demande.decider(DecisionConseiller.REFUSER, motif))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("motif");
        assertThat(demande.statut()).isEqualTo(StatutDemande.A_ETUDIER);
    }

    @Test
    void neDecidePasAvantLeScoring() {
        demande.soumettre();

        assertThatThrownBy(() -> demande.decider(DecisionConseiller.ACCEPTER, null))
                .isInstanceOf(DecisionImpossibleException.class);
    }

    private void mettreAEtude() {
        demande.soumettre();
        demande.mettreAEtude();
    }
}
