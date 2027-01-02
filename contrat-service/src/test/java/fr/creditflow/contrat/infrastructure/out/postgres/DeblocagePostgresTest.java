package fr.creditflow.contrat.infrastructure.out.postgres;

import static org.assertj.core.api.Assertions.assertThat;

import fr.creditflow.contrat.ConteneursDeTest;
import fr.creditflow.contrat.application.port.out.ContratRepository;
import fr.creditflow.contrat.application.port.out.TrouverContratsSignes;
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
class DeblocagePostgresTest {

    @Autowired
    private ContratRepository repository;

    @Autowired
    private TrouverContratsSignes trouverContratsSignes;

    @Test
    void trouveSeulementLesContratsSignes() {
        Contrat aSigner = nouveauContrat();
        Contrat signe = contratSigne();
        repository.enregistrer(aSigner);
        repository.enregistrer(signe);

        assertThat(trouverContratsSignes.trouverSignes())
                .contains(signe)
                .doesNotContain(aSigner);
    }

    @Test
    void conserveLeDeblocage() {
        Instant date = Instant.parse("2027-01-20T05:00:00Z");
        Contrat contrat = contratSigne();
        contrat.debloquerFonds(date);

        repository.enregistrer(contrat);

        Contrat relu = repository.trouverParId(contrat.id()).orElseThrow();
        assertThat(relu.statut()).isEqualTo(StatutContrat.FONDS_DEBLOQUES);
        assertThat(relu.dateDeblocage()).isEqualTo(date);
    }

    private Contrat contratSigne() {
        Contrat contrat = nouveauContrat();
        contrat.demanderSignature("123456");
        contrat.signer("123456", Instant.parse("2027-01-02T13:00:00Z"));
        return contrat;
    }

    private Contrat nouveauContrat() {
        return Contrat.creer(UUID.randomUUID(), new BigDecimal("10000"), 48,
                new BigDecimal("5"), new BigDecimal("230.29"));
    }
}
