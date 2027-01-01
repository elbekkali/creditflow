package fr.creditflow.scoring.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.creditflow.scoring.application.port.out.DossierScoring;
import fr.creditflow.scoring.domain.DossierIntrouvableException;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ConsulterDossierServiceTest {

    @Test
    void renvoieLeDossierTrouve() {
        var dossier = new DossierScoring(Instant.now(), null, null, null);
        var service = new ConsulterDossierService(id -> Optional.of(dossier));

        assertThat(service.consulter(UUID.randomUUID())).isEqualTo(dossier);
    }

    @Test
    void signaleUnDossierAbsent() {
        var service = new ConsulterDossierService(id -> Optional.empty());

        assertThatThrownBy(() -> service.consulter(UUID.randomUUID()))
                .isInstanceOf(DossierIntrouvableException.class);
    }
}
