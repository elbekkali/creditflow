package fr.creditflow.scoring.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import fr.creditflow.scoring.application.port.in.DemandeAEvaluer;
import fr.creditflow.scoring.domain.Avis;
import fr.creditflow.scoring.domain.Decision;
import fr.creditflow.scoring.domain.ReglesOctroi;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class EvaluerDemandeServiceTest {

    private final ReglesOctroi regles =
            new ReglesOctroi(new BigDecimal("35"), new BigDecimal("50"));
    private final DemandeAEvaluer demande = new DemandeAEvaluer(UUID.randomUUID(),
            new BigDecimal("3000"), new BigDecimal("700"), new BigDecimal("283.07"));

    @Test
    void donneUnAvisFavorableAUnDossierSimple() {
        Decision decision = new EvaluerDemandeService(id -> false, regles).evaluer(demande);

        assertThat(decision.avis()).isEqualTo(Avis.FAVORABLE);
        assertThat(decision.evaluation().tauxEndettement().pourcentage())
                .isEqualByComparingTo("32.77");
    }

    @Test
    void tientCompteDuFicp() {
        Decision decision = new EvaluerDemandeService(id -> true, regles).evaluer(demande);

        assertThat(decision.avis()).isEqualTo(Avis.DEFAVORABLE);
    }
}
