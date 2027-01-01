package fr.creditflow.scoring.domain;

import java.time.Instant;
import java.util.UUID;

public record ScoringTermine(
        UUID idEvenement,
        Instant date,
        UUID idDemande,
        Avis avis,
        String motif) {

    public static ScoringTermine depuis(UUID idDemande, Decision decision) {
        return new ScoringTermine(
                UUID.randomUUID(), Instant.now(), idDemande, decision.avis(), decision.motif());
    }
}
