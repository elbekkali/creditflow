package fr.creditflow.contrat.infrastructure.out.postgres;

import static org.assertj.core.api.Assertions.assertThat;

import fr.creditflow.contrat.ConteneursDeTest;
import fr.creditflow.contrat.application.port.out.ContratRepository;
import fr.creditflow.contrat.domain.Contrat;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(ConteneursDeTest.class)
class ContratRepositoryPostgresTest {

    @Autowired
    private ContratRepository repository;

    @Test
    void retrouveUnContratParSonId() {
        Contrat contrat = Contrat.creer(UUID.randomUUID(), new BigDecimal("15000"), 60,
                new BigDecimal("5"), new BigDecimal("283.07"));
        repository.enregistrer(contrat);

        Contrat relu = repository.trouverParId(contrat.id()).orElseThrow();

        assertThat(relu.idDemande()).isEqualTo(contrat.idDemande());
        assertThat(relu.montant()).isEqualByComparingTo("15000");
    }
}
