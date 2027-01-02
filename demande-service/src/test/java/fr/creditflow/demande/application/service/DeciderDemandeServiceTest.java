package fr.creditflow.demande.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.creditflow.demande.domain.DecisionConseiller;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.DemandeAcceptee;
import fr.creditflow.demande.domain.DemandeRefusee;
import fr.creditflow.demande.domain.EvenementDecision;
import fr.creditflow.demande.domain.SituationFinanciere;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DeciderDemandeServiceTest {

    private final DemandeRepositoryEnMemoire repository = new DemandeRepositoryEnMemoire();
    private final List<EvenementDecision> evenements = new ArrayList<>();
    private final DeciderDemandeService service =
            new DeciderDemandeService(repository, evenements::add,
                    new SimulerCreditService(new BigDecimal("5")));
    private final Demande demande = Demande.creer(new BigDecimal("15000"), 60,
            new SituationFinanciere(new BigDecimal("3000"), new BigDecimal("1200")));

    @BeforeEach
    void enregistrerUneDemandeAEtudier() {
        demande.soumettre();
        demande.mettreAEtude();
        repository.enregistrer(demande);
    }

    @Test
    void publieLAcceptation() {
        service.decider(demande.id(), DecisionConseiller.ACCEPTER, null);

        assertThat(evenements).hasSize(1);
        assertThat(evenements.getFirst()).isInstanceOf(DemandeAcceptee.class);
        assertThat(evenements.getFirst().idDemande()).isEqualTo(demande.id());
    }

    @Test
    void publieLeRefusAvecSonMotif() {
        service.decider(demande.id(), DecisionConseiller.REFUSER, "Revenus trop irréguliers");

        assertThat(evenements).hasSize(1);
        assertThat(evenements.getFirst()).isInstanceOfSatisfying(DemandeRefusee.class,
                refus -> assertThat(refus.motif()).isEqualTo("Revenus trop irréguliers"));
    }

    @Test
    void nePublieRienSiLaDecisionEstInvalide() {
        assertThatThrownBy(() -> service.decider(demande.id(), DecisionConseiller.REFUSER, " "))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(evenements).isEmpty();
    }
}
