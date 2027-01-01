package fr.creditflow.scoring.application.port.in;

import java.math.BigDecimal;
import java.util.UUID;

public record DemandeAEvaluer(
        UUID idDemande,
        BigDecimal revenusMensuels,
        BigDecimal chargesMensuelles,
        BigDecimal mensualite) {
}
