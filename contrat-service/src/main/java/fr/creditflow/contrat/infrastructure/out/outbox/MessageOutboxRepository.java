package fr.creditflow.contrat.infrastructure.out.outbox;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface MessageOutboxRepository extends JpaRepository<MessageOutbox, Long> {

    /** Les messages pas encore envoyés, du plus ancien au plus récent. */
    List<MessageOutbox> findTop100ByEnvoyeLeIsNullOrderById();
}
