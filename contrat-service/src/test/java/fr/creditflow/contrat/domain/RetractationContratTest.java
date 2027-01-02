package fr.creditflow.contrat.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class RetractationContratTest {

    private static final String SIGNATURE = "2027-01-02T13:00:00Z";

    @Test
    void leDernierJourEstLeQuatorzieme() {
        assertThat(contratSigneLe(SIGNATURE).dernierJourRetractation())
                .isEqualTo(LocalDate.of(2027, 1, 16));
    }

    @Test
    void compteLesJoursALHeureDeParis() {
        // 23 h 30 en temps universel le 2, c'est déjà 0 h 30 le 3 à Paris
        assertThat(contratSigneLe("2027-01-02T23:30:00Z").dernierJourRetractation())
                .isEqualTo(LocalDate.of(2027, 1, 17));
    }

    @Test
    void accepteLeQuatorziemeJourJusquAMinuit() {
        Contrat contrat = contratSigneLe(SIGNATURE);
        Instant derniereMinute = Instant.parse("2027-01-16T22:59:00Z");

        contrat.seRetracter(derniereMinute);

        assertThat(contrat.statut()).isEqualTo(StatutContrat.RETRACTE);
        assertThat(contrat.dateRetractation()).isEqualTo(derniereMinute);
    }

    @Test
    void refuseLeQuinziemeJour() {
        Contrat contrat = contratSigneLe(SIGNATURE);

        assertThatThrownBy(() -> contrat.seRetracter(Instant.parse("2027-01-16T23:00:00Z")))
                .isInstanceOf(RetractationImpossibleException.class)
                .hasMessageContaining("délai");
        assertThat(contrat.statut()).isEqualTo(StatutContrat.SIGNE);
    }

    @Test
    void refuseSiLeContratNEstPasSigne() {
        assertThatThrownBy(() -> contratASigner().seRetracter(Instant.parse(SIGNATURE)))
                .isInstanceOf(RetractationImpossibleException.class)
                .hasMessageContaining("signé");
    }

    @Test
    void refuseUneSecondeRetractation() {
        Contrat contrat = contratSigneLe(SIGNATURE);
        contrat.seRetracter(Instant.parse("2027-01-03T10:00:00Z"));

        assertThatThrownBy(() -> contrat.seRetracter(Instant.parse("2027-01-04T10:00:00Z")))
                .isInstanceOf(RetractationImpossibleException.class);
    }

    private Contrat contratSigneLe(String date) {
        Contrat contrat = contratASigner();
        contrat.demanderSignature("123456");
        contrat.signer("123456", Instant.parse(date));
        return contrat;
    }

    private Contrat contratASigner() {
        return Contrat.creer(UUID.randomUUID(), new BigDecimal("10000"), 48,
                new BigDecimal("5"), new BigDecimal("230.29"));
    }
}
