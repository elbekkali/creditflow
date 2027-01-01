package fr.creditflow.demande.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record DemandeSoumise(
        UUID idEvenement,
        Instant date,
        UUID idDemande,
        BigDecimal montant,
        int dureeEnMois,
        BigDecimal revenusMensuels,
        BigDecimal chargesMensuelles) {

    public static DemandeSoumise depuis(Demande demande) {
        return new DemandeSoumise(
                UUID.randomUUID(),
                Instant.now(),
                demande.id(),
                demande.montant(),
                demande.dureeEnMois(),
                demande.situation().revenusMensuels(),
                demande.situation().chargesMensuelles());
    }
}
