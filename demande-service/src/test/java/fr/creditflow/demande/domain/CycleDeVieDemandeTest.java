package fr.creditflow.demande.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CycleDeVieDemandeTest {

    private final Demande demande = Demande.creer(
            new BigDecimal("10000"), 48,
            new SituationFinanciere(new BigDecimal("2500"), new BigDecimal("600")));

    @Test
    void uneNouvelleDemandeEstUnBrouillon() {
        assertThat(demande.statut()).isEqualTo(StatutDemande.BROUILLON);
    }

    @Test
    void unBrouillonPeutEtreSoumis() {
        demande.soumettre();

        assertThat(demande.statut()).isEqualTo(StatutDemande.SOUMISE);
    }

    @Test
    void unConseillerPeutAccepterUneDemandeAEtudier() {
        demande.soumettre();
        demande.mettreAEtude();
        demande.accepter();

        assertThat(demande.statut()).isEqualTo(StatutDemande.ACCEPTEE);
    }

    @Test
    void uneDemandeSoumisePeutEtreRefuseeDirectement() {
        demande.soumettre();
        demande.refuser();

        assertThat(demande.statut()).isEqualTo(StatutDemande.REFUSEE);
    }

    @Test
    void unBrouillonNePeutPasEtreAccepte() {
        assertThatThrownBy(demande::accepter)
                .isInstanceOf(TransitionInterditeException.class);
        assertThat(demande.statut()).isEqualTo(StatutDemande.BROUILLON);
    }

    @Test
    void uneDemandeRefuseeNePeutPlusEtreAcceptee() {
        demande.soumettre();
        demande.refuser();

        assertThatThrownBy(demande::accepter)
                .isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void uneDemandeSoumisePeutEtreAccepteeDirectement() {
        demande.soumettre();
        demande.accepter();

        assertThat(demande.statut()).isEqualTo(StatutDemande.ACCEPTEE);
    }
}
