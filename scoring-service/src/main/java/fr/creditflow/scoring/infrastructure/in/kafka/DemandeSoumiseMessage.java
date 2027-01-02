package fr.creditflow.scoring.infrastructure.in.kafka;

import java.math.BigDecimal;
import java.util.UUID;

record DemandeSoumiseMessage(
        UUID idEvenement,
        UUID idDemande,
        BigDecimal revenusMensuels,
        BigDecimal chargesMensuelles,
        BigDecimal mensualite) {
}
