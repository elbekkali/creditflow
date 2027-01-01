package fr.creditflow.scoring.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import fr.creditflow.scoring.application.port.in.DemandeAEvaluer;
import fr.creditflow.scoring.application.port.out.DossierScoring;
import fr.creditflow.scoring.domain.Avis;
import fr.creditflow.scoring.domain.Decision;
import fr.creditflow.scoring.domain.ReglesOctroi;
import fr.creditflow.scoring.domain.ScoringTermine;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class EvaluerDemandeServiceTest {

    private final ReglesOctroi regles =
            new ReglesOctroi(new BigDecimal("35"), new BigDecimal("50"));
    private final List<DossierScoring> dossiers = new ArrayList<>();
    private final List<ScoringTermine> evenements = new ArrayList<>();
    private final DemandeAEvaluer demande = new DemandeAEvaluer(UUID.randomUUID(),
            new BigDecimal("3000"), new BigDecimal("700"), new BigDecimal("283.07"));

    @Test
    void donneUnAvisFavorableAUnDossierSimple() {
        Decision decision = service(false).evaluer(demande);

        assertThat(decision.avis()).isEqualTo(Avis.FAVORABLE);
        assertThat(decision.evaluation().tauxEndettement().pourcentage())
                .isEqualByComparingTo("32.77");
    }

    @Test
    void tientCompteDuFicp() {
        Decision decision = service(true).evaluer(demande);

        assertThat(decision.avis()).isEqualTo(Avis.DEFAVORABLE);
    }

    @Test
    void conserveLeDossierPourPouvoirLExpliquer() {
        Decision decision = service(false).evaluer(demande);

        assertThat(dossiers).hasSize(1);
        DossierScoring dossier = dossiers.getFirst();
        assertThat(dossier.date()).isNotNull();
        assertThat(dossier.demande()).isEqualTo(demande);
        assertThat(dossier.regles()).isEqualTo(regles);
        assertThat(dossier.decision()).isEqualTo(decision);
    }

    @Test
    void publieLeResultat() {
        service(false).evaluer(demande);

        assertThat(evenements).hasSize(1);
        assertThat(evenements.getFirst().idDemande()).isEqualTo(demande.idDemande());
        assertThat(evenements.getFirst().avis()).isEqualTo(Avis.FAVORABLE);
    }

    private EvaluerDemandeService service(boolean fiche) {
        return new EvaluerDemandeService(id -> fiche, regles, dossiers::add, evenements::add);
    }
}
