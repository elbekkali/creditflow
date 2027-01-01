package fr.creditflow.demande.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record DemandeAcceptee(
        UUID idEvenement,
        Instant date,
        UUID idDemande,
        BigDecimal montant,
        int dureeEnMois) implements EvenementDecision {

    public static DemandeAcceptee depuis(Demande demande) {
        return new DemandeAcceptee(UUID.randomUUID(), Instant.now(),
                demande.id(), demande.montant(), demande.dureeEnMois());
    }
}
