package fr.creditflow.scoring.infrastructure.out.mongo;

import static org.assertj.core.api.Assertions.assertThat;

import fr.creditflow.scoring.ConteneursDeTest;
import fr.creditflow.scoring.application.port.in.DemandeAEvaluer;
import fr.creditflow.scoring.application.port.out.DossierScoring;
import fr.creditflow.scoring.application.port.out.DossierScoringRepository;
import fr.creditflow.scoring.application.port.out.TrouverDossierScoring;
import fr.creditflow.scoring.domain.Avis;
import fr.creditflow.scoring.domain.Decision;
import fr.creditflow.scoring.domain.Evaluation;
import fr.creditflow.scoring.domain.ReglesOctroi;
import fr.creditflow.scoring.domain.TauxEndettement;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(ConteneursDeTest.class)
class TrouverDossierScoringMongoTest {

    @Autowired
    private DossierScoringRepository repository;

    @Autowired
    private TrouverDossierScoring trouverDossier;

    @Test
    void relitUnDossierEnregistre() {
        UUID id = UUID.randomUUID();
        var demande = new DemandeAEvaluer(id,
                new BigDecimal("3000"), new BigDecimal("1200"), new BigDecimal("283.07"));
        var regles = new ReglesOctroi(new BigDecimal("35"), new BigDecimal("50"));
        var evaluation = new Evaluation(new TauxEndettement(new BigDecimal("49.44")), false);
        var decision = new Decision(Avis.A_ETUDIER, "Taux intermédiaire", evaluation);
        repository.enregistrer(new DossierScoring(Instant.now(), demande, regles, decision));

        DossierScoring relu = trouverDossier.trouver(id).orElseThrow();

        assertThat(relu.date()).isNotNull();
        assertThat(relu.demande()).isEqualTo(demande);
        assertThat(relu.regles()).isEqualTo(regles);
        assertThat(relu.decision()).isEqualTo(decision);
    }
}
