package fr.creditflow.contrat.infrastructure.out.postgres;

import static org.assertj.core.api.Assertions.assertThat;

import fr.creditflow.contrat.ConteneursDeTest;
import fr.creditflow.contrat.application.port.out.ContratRepository;
import fr.creditflow.contrat.domain.Contrat;
import fr.creditflow.contrat.domain.StatutContrat;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(ConteneursDeTest.class)
class SignaturePostgresTest {

    @Autowired
    private ContratRepository repository;

    @Test
    void conserveLaSignature() {
        Instant date = Instant.parse("2027-01-02T13:00:00Z");
        Contrat contrat = Contrat.creer(UUID.randomUUID(), new BigDecimal("10000"), 48,
                new BigDecimal("5"), new BigDecimal("230.29"));
        contrat.demanderSignature("123456");
        repository.enregistrer(contrat);

        Contrat aSigner = repository.trouverParId(contrat.id()).orElseThrow();
        aSigner.signer("123456", date);
        repository.enregistrer(aSigner);

        Contrat relu = repository.trouverParId(contrat.id()).orElseThrow();
        assertThat(relu.statut()).isEqualTo(StatutContrat.SIGNE);
        assertThat(relu.dateSignature()).isEqualTo(date);
    }
}
