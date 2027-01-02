package fr.creditflow.contrat.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SignatureContratTest {

    private static final Instant DATE = Instant.parse("2027-01-02T13:00:00Z");

    private final Contrat contrat = Contrat.creer(UUID.randomUUID(), new BigDecimal("10000"), 48,
            new BigDecimal("5"), new BigDecimal("230.29"));

    @Test
    void signeAvecLeBonCode() {
        contrat.demanderSignature("123456");

        contrat.signer("123456", DATE);

        assertThat(contrat.statut()).isEqualTo(StatutContrat.SIGNE);
        assertThat(contrat.dateSignature()).isEqualTo(DATE);
        assertThat(contrat.codeSignature()).isNull();
    }

    @Test
    void refuseUnMauvaisCode() {
        contrat.demanderSignature("123456");

        assertThatThrownBy(() -> contrat.signer("000000", DATE))
                .isInstanceOf(CodeSignatureInvalideException.class);
        assertThat(contrat.statut()).isEqualTo(StatutContrat.A_SIGNER);
    }

    @Test
    void refuseDeSignerSansCodeDemande() {
        assertThatThrownBy(() -> contrat.signer(null, DATE))
                .isInstanceOf(CodeSignatureInvalideException.class);
    }

    @Test
    void refuseUneSecondeSignature() {
        contrat.demanderSignature("123456");
        contrat.signer("123456", DATE);

        assertThatThrownBy(() -> contrat.signer("123456", DATE.plusSeconds(60)))
                .isInstanceOf(ContratDejaSigneException.class);
        assertThat(contrat.dateSignature()).isEqualTo(DATE);
    }

    @Test
    void refuseUnNouveauCodeApresLaSignature() {
        contrat.demanderSignature("123456");
        contrat.signer("123456", DATE);

        assertThatThrownBy(() -> contrat.demanderSignature("654321"))
                .isInstanceOf(ContratDejaSigneException.class);
    }
}
