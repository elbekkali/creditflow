package fr.creditflow.scoring.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ReglesOctroiTest {

    private final ReglesOctroi regles =
            new ReglesOctroi(new BigDecimal("35"), new BigDecimal("50"));

    @ParameterizedTest(name = "{0} % donne {1}")
    @CsvSource({
            "20, FAVORABLE",
            "35, FAVORABLE",
            "35.01, A_ETUDIER",
            "50, A_ETUDIER",
            "50.01, DEFAVORABLE"
    })
    void decideSelonLeTaux(BigDecimal taux, Avis avisAttendu) {
        Decision decision = regles.decider(new Evaluation(new TauxEndettement(taux), false));

        assertThat(decision.avis()).isEqualTo(avisAttendu);
        assertThat(decision.motif()).isNotBlank();
    }

    @Test
    void unePersonneFicheeRecoitUnAvisDefavorable() {
        Decision decision = regles.decider(
                new Evaluation(new TauxEndettement(new BigDecimal("10")), true));

        assertThat(decision.avis()).isEqualTo(Avis.DEFAVORABLE);
        assertThat(decision.motif()).contains("FICP");
    }
}
