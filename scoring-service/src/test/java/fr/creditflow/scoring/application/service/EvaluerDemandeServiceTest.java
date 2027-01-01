package fr.creditflow.scoring.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import fr.creditflow.scoring.application.port.in.DemandeAEvaluer;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class EvaluerDemandeServiceTest {

    @Test
    void calculeLeTauxDEndettementDeLaDemande() {
        var demande = new DemandeAEvaluer(UUID.randomUUID(),
                new BigDecimal("3000"), new BigDecimal("700"), new BigDecimal("283.07"));

        var taux = new EvaluerDemandeService().evaluer(demande);

        assertThat(taux.pourcentage()).isEqualByComparingTo("32.77");
    }
}
