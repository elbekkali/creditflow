package fr.creditflow.contrat.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.creditflow.contrat.application.port.in.CreerContratCommande;
import fr.creditflow.contrat.domain.ContratIntrouvableException;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CreerContratServiceTest {

    private final ContratRepositoryEnMemoire repository = new ContratRepositoryEnMemoire();
    private final CreerContratService service = new CreerContratService(repository);
    private final CreerContratCommande commande = new CreerContratCommande(
            UUID.randomUUID(), new BigDecimal("10000"), 48,
            new BigDecimal("5"), new BigDecimal("230.29"));

    @Test
    void creeUnContratPourLaDemande() {
        service.creer(commande);

        assertThat(repository.contrats).hasSize(1);
        assertThat(repository.contrats.getFirst().idDemande()).isEqualTo(commande.idDemande());
    }

    @Test
    void neCreePasUnSecondContratPourLaMemeDemande() {
        service.creer(commande);
        service.creer(commande);

        assertThat(repository.contrats).hasSize(1);
    }

    @Test
    void signaleUnContratAbsent() {
        var consultation = new ConsulterContratService(repository);

        assertThatThrownBy(() -> consultation.consulterParDemande(UUID.randomUUID()))
                .isInstanceOf(ContratIntrouvableException.class);
    }
}
