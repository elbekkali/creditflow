package fr.creditflow.contrat.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.creditflow.contrat.domain.Contrat;
import fr.creditflow.contrat.domain.ContratIntrouvableException;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ConsulterEcheancierServiceTest {

    private final ContratRepositoryEnMemoire repository = new ContratRepositoryEnMemoire();
    private final ConsulterEcheancierService service = new ConsulterEcheancierService(repository);

    @Test
    void retourneLEcheancierDuContrat() {
        Contrat contrat = Contrat.creer(UUID.randomUUID(), new BigDecimal("1200"), 12,
                BigDecimal.ZERO, new BigDecimal("100"));
        repository.enregistrer(contrat);

        assertThat(service.consulterEcheancier(contrat.id())).hasSize(12);
    }

    @Test
    void signaleUnContratInconnu() {
        assertThatThrownBy(() -> service.consulterEcheancier(UUID.randomUUID()))
                .isInstanceOf(ContratIntrouvableException.class);
    }
}
