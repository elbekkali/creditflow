package fr.creditflow.contrat.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DeblocageContratTest {

    private static final Instant SIGNATURE = Instant.parse("2027-01-02T13:00:00Z");
    private static final Instant QUATORZIEME_JOUR = Instant.parse("2027-01-16T22:59:00Z");
    private static final Instant QUINZIEME_JOUR = Instant.parse("2027-01-16T23:00:00Z");

    private final Contrat contrat = nouveauContrat();

    @BeforeEach
    void signer() {
        contrat.demanderSignature("123456");
        contrat.signer("123456", SIGNATURE);
    }

    @Test
    void attendLaFinDuDelai() {
        assertThat(contrat.peutEtreDebloque(QUATORZIEME_JOUR)).isFalse();
    }

    @Test
    void estPossibleLeQuinziemeJour() {
        assertThat(contrat.peutEtreDebloque(QUINZIEME_JOUR)).isTrue();
    }

    @Test
    void estImpossibleSansSignature() {
        assertThat(nouveauContrat().peutEtreDebloque(QUINZIEME_JOUR)).isFalse();
    }

    @Test
    void estImpossibleApresUneRetractation() {
        contrat.seRetracter(SIGNATURE.plusSeconds(60));

        assertThat(contrat.peutEtreDebloque(QUINZIEME_JOUR)).isFalse();
    }

    @Test
    void debloqueLesFonds() {
        contrat.debloquerFonds(QUINZIEME_JOUR);

        assertThat(contrat.statut()).isEqualTo(StatutContrat.FONDS_DEBLOQUES);
        assertThat(contrat.dateDeblocage()).isEqualTo(QUINZIEME_JOUR);
    }

    @Test
    void refuseDeDebloquerTropTot() {
        assertThatThrownBy(() -> contrat.debloquerFonds(QUATORZIEME_JOUR))
                .isInstanceOf(DeblocageImpossibleException.class);
        assertThat(contrat.statut()).isEqualTo(StatutContrat.SIGNE);
    }

    private static Contrat nouveauContrat() {
        return Contrat.creer(UUID.randomUUID(), new BigDecimal("10000"), 48,
                new BigDecimal("5"), new BigDecimal("230.29"));
    }
}
