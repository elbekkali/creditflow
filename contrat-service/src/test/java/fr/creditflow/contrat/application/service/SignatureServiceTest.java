package fr.creditflow.contrat.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.creditflow.contrat.domain.Contrat;
import fr.creditflow.contrat.domain.ContratIntrouvableException;
import fr.creditflow.contrat.domain.StatutContrat;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SignatureServiceTest {

    private static final Instant MAINTENANT = Instant.parse("2027-01-02T13:00:00Z");

    private final ContratRepositoryEnMemoire repository = new ContratRepositoryEnMemoire();
    private final List<String> codesEnvoyes = new ArrayList<>();
    private final DemanderCodeSignatureService demanderCode = new DemanderCodeSignatureService(
            repository, () -> "123456", (idContrat, code) -> codesEnvoyes.add(code));
    private final SignerContratService signerContrat =
            new SignerContratService(repository, () -> MAINTENANT);
    private final Contrat contrat = Contrat.creer(UUID.randomUUID(), new BigDecimal("10000"), 48,
            new BigDecimal("5"), new BigDecimal("230.29"));

    @BeforeEach
    void enregistrerLeContrat() {
        repository.enregistrer(contrat);
    }

    @Test
    void envoieUnCodeAuClient() {
        demanderCode.demanderCode(contrat.id());

        assertThat(codesEnvoyes).containsExactly("123456");
    }

    @Test
    void signeALaDateDeLHorloge() {
        demanderCode.demanderCode(contrat.id());

        signerContrat.signer(contrat.id(), "123456");

        Contrat signe = repository.trouverParId(contrat.id()).orElseThrow();
        assertThat(signe.statut()).isEqualTo(StatutContrat.SIGNE);
        assertThat(signe.dateSignature()).isEqualTo(MAINTENANT);
    }

    @Test
    void signaleUnContratInconnu() {
        assertThatThrownBy(() -> signerContrat.signer(UUID.randomUUID(), "123456"))
                .isInstanceOf(ContratIntrouvableException.class);
    }
}
