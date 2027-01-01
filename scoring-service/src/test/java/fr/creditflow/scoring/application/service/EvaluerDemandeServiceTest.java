package fr.creditflow.scoring.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import fr.creditflow.scoring.application.port.in.DemandeAEvaluer;
import fr.creditflow.scoring.domain.Evaluation;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class EvaluerDemandeServiceTest {

    private final DemandeAEvaluer demande = new DemandeAEvaluer(UUID.randomUUID(),
            new BigDecimal("3000"), new BigDecimal("700"), new BigDecimal("283.07"));

    @Test
    void evalueUnePersonneNonFichee() {
        Evaluation evaluation = new EvaluerDemandeService(id -> false).evaluer(demande);

        assertThat(evaluation.tauxEndettement().pourcentage()).isEqualByComparingTo("32.77");
        assertThat(evaluation.ficheAuFicp()).isFalse();
    }

    @Test
    void signaleUnePersonneFichee() {
        Evaluation evaluation = new EvaluerDemandeService(id -> true).evaluer(demande);

        assertThat(evaluation.ficheAuFicp()).isTrue();
    }
}
