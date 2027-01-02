package fr.creditflow.demande.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record DemandeAcceptee(
        UUID idEvenement,
        Instant date,
        UUID idDemande,
        BigDecimal montant,
        int dureeEnMois,
        BigDecimal tauxAnnuel,
        BigDecimal mensualite) implements EvenementDecision {

    public static DemandeAcceptee depuis(Demande demande, Simulation simulation) {
        return new DemandeAcceptee(UUID.randomUUID(), Instant.now(),
                demande.id(), demande.montant(), demande.dureeEnMois(),
                simulation.tauxAnnuel(), simulation.mensualite());
    }
}
