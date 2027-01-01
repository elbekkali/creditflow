package fr.creditflow.scoring.infrastructure.out.mongo;

import static org.assertj.core.api.Assertions.assertThat;

import fr.creditflow.scoring.ConteneursDeTest;
import fr.creditflow.scoring.application.port.in.DemandeAEvaluer;
import fr.creditflow.scoring.application.port.out.DossierScoring;
import fr.creditflow.scoring.application.port.out.DossierScoringRepository;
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
class DossierScoringRepositoryMongoTest {

    @Autowired
    private DossierScoringRepository repository;

    @Autowired
    private DossierScoringSpringRepository springRepository;

    @Test
    void enregistreLesDonneesLesReglesEtLAvis() {
        UUID id = UUID.randomUUID();
        var demande = new DemandeAEvaluer(id,
                new BigDecimal("3000"), new BigDecimal("1200"), new BigDecimal("283.07"));
        var regles = new ReglesOctroi(new BigDecimal("35"), new BigDecimal("50"));
        var evaluation = new Evaluation(new TauxEndettement(new BigDecimal("49.44")), false);
        var decision = new Decision(Avis.A_ETUDIER, "Taux intermédiaire", evaluation);

        repository.enregistrer(new DossierScoring(Instant.now(), demande, regles, decision));

        DossierScoringDocument document = springRepository.findById(id.toString()).orElseThrow();
        assertThat(document.avis()).isEqualTo(Avis.A_ETUDIER);
        assertThat(document.motif()).isEqualTo("Taux intermédiaire");
        assertThat(document.donnees().tauxEndettement()).isEqualByComparingTo("49.44");
        assertThat(document.regles().seuil()).isEqualByComparingTo("35");
        assertThat(document.regles().plafond()).isEqualByComparingTo("50");
    }
}
