package fr.creditflow.contrat.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.creditflow.contrat.domain.Contrat;
import fr.creditflow.contrat.domain.ContratIntrouvableException;
import fr.creditflow.contrat.domain.StatutContrat;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SeRetracterServiceTest {

    private static final Instant SIGNATURE = Instant.parse("2027-01-02T13:00:00Z");
    private static final Instant LENDEMAIN = Instant.parse("2027-01-03T13:00:00Z");

    private final ContratRepositoryEnMemoire repository = new ContratRepositoryEnMemoire();
    private final SeRetracterService service = new SeRetracterService(repository, () -> LENDEMAIN);

    @Test
    void enregistreLaRetractationALaDateDeLHorloge() {
        Contrat contrat = Contrat.creer(UUID.randomUUID(), new BigDecimal("10000"), 48,
                new BigDecimal("5"), new BigDecimal("230.29"));
        contrat.demanderSignature("123456");
        contrat.signer("123456", SIGNATURE);
        repository.enregistrer(contrat);

        service.seRetracter(contrat.id());

        Contrat relu = repository.trouverParId(contrat.id()).orElseThrow();
        assertThat(relu.statut()).isEqualTo(StatutContrat.RETRACTE);
        assertThat(relu.dateRetractation()).isEqualTo(LENDEMAIN);
    }

    @Test
    void signaleUnContratInconnu() {
        assertThatThrownBy(() -> service.seRetracter(UUID.randomUUID()))
                .isInstanceOf(ContratIntrouvableException.class);
    }
}
