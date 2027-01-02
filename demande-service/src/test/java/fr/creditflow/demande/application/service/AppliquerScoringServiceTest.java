package fr.creditflow.demande.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.creditflow.demande.domain.AvisScoring;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.DemandeAcceptee;
import fr.creditflow.demande.domain.DemandeIntrouvableException;
import fr.creditflow.demande.domain.DemandeRefusee;
import fr.creditflow.demande.domain.EvenementDecision;
import fr.creditflow.demande.domain.SituationFinanciere;
import fr.creditflow.demande.domain.StatutDemande;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AppliquerScoringServiceTest {

    private final DemandeRepositoryEnMemoire repository = new DemandeRepositoryEnMemoire();
    private final List<EvenementDecision> evenements = new ArrayList<>();
    private final AppliquerScoringService service = new AppliquerScoringService(
            repository, evenements::add, new SimulerCreditService(new BigDecimal("5")));

    @ParameterizedTest(name = "{0} donne {1}")
    @CsvSource({
            "FAVORABLE, ACCEPTEE",
            "A_ETUDIER, A_ETUDIER",
            "DEFAVORABLE, REFUSEE"
    })
    void changeLeStatutSelonLAvis(AvisScoring avis, StatutDemande statutAttendu) {
        Demande demande = demandeSoumise();

        service.appliquer(demande.id(), avis, "Motif du scoring");

        assertThat(repository.trouverParId(demande.id()).orElseThrow().statut())
                .isEqualTo(statutAttendu);
    }

    @Test
    void publieUneAcceptationAutomatique() {
        Demande demande = demandeSoumise();

        service.appliquer(demande.id(), AvisScoring.FAVORABLE, "Taux acceptable");

        assertThat(evenements).hasSize(1);
        assertThat(evenements.getFirst()).isInstanceOfSatisfying(DemandeAcceptee.class, acceptee -> {
            assertThat(acceptee.idDemande()).isEqualTo(demande.id());
            assertThat(acceptee.tauxAnnuel()).isEqualByComparingTo("5");
            assertThat(acceptee.mensualite()).isEqualByComparingTo("230.29");
        });
    }

    @Test
    void publieUnRefusAutomatiqueAvecSonMotif() {
        Demande demande = demandeSoumise();

        service.appliquer(demande.id(), AvisScoring.DEFAVORABLE, "Inscription au FICP");

        assertThat(evenements).hasSize(1);
        assertThat(evenements.getFirst()).isInstanceOfSatisfying(DemandeRefusee.class,
                refusee -> assertThat(refusee.motif()).isEqualTo("Inscription au FICP"));
    }

    @Test
    void nePublieRienTantQueLeConseillerNAPasDecide() {
        Demande demande = demandeSoumise();

        service.appliquer(demande.id(), AvisScoring.A_ETUDIER, "Taux intermédiaire");

        assertThat(evenements).isEmpty();
    }

    @Test
    void ignoreUnAvisRecuDeuxFois() {
        Demande demande = demandeSoumise();
        demande.accepter();

        service.appliquer(demande.id(), AvisScoring.DEFAVORABLE, "Motif du scoring");

        assertThat(demande.statut()).isEqualTo(StatutDemande.ACCEPTEE);
        assertThat(evenements).isEmpty();
    }

    @Test
    void signaleUneDemandeInconnue() {
        assertThatThrownBy(() -> service.appliquer(
                UUID.randomUUID(), AvisScoring.FAVORABLE, "Motif du scoring"))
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
