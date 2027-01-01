package fr.creditflow.demande.domain;

import java.time.Instant;
import java.util.UUID;

public record DemandeRefusee(
        UUID idEvenement,
        Instant date,
        UUID idDemande,
        String motif) implements EvenementDecision {

    public static DemandeRefusee depuis(Demande demande) {
        return new DemandeRefusee(UUID.randomUUID(), Instant.now(),
                demande.id(), demande.motifDecision());
    }
}
