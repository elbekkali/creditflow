package fr.creditflow.demande.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.creditflow.demande.domain.AvisScoring;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.DemandeIntrouvableException;
import fr.creditflow.demande.domain.SituationFinanciere;
import fr.creditflow.demande.domain.StatutDemande;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AppliquerScoringServiceTest {

    private final DemandeRepositoryEnMemoire repository = new DemandeRepositoryEnMemoire();
    private final AppliquerScoringService service = new AppliquerScoringService(repository);

    @ParameterizedTest(name = "{0} donne {1}")
    @CsvSource({
            "FAVORABLE, ACCEPTEE",
            "A_ETUDIER, A_ETUDIER",
            "DEFAVORABLE, REFUSEE"
    })
    void changeLeStatutSelonLAvis(AvisScoring avis, StatutDemande statutAttendu) {
        Demande demande = demandeSoumise();

        service.appliquer(demande.id(), avis);

        assertThat(repository.trouverParId(demande.id()).orElseThrow().statut())
                .isEqualTo(statutAttendu);
    }

    @Test
    void ignoreUnAvisRecuDeuxFois() {
        Demande demande = demandeSoumise();
        demande.accepter();

        service.appliquer(demande.id(), AvisScoring.DEFAVORABLE);

        assertThat(demande.statut()).isEqualTo(StatutDemande.ACCEPTEE);
    }

    @Test
    void signaleUneDemandeInconnue() {
        assertThatThrownBy(() -> service.appliquer(UUID.randomUUID(), AvisScoring.FAVORABLE))
                .isInstanceOf(DemandeIntrouvableException.class);
    }

    private Demande demandeSoumise() {
        Demande demande = Demande.creer(new BigDecimal("10000"), 48,
                new SituationFinanciere(new BigDecimal("2500"), new BigDecimal("600")));
        demande.soumettre();
        repository.enregistrer(demande);
        return demande;
    }
}
