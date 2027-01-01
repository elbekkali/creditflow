package fr.creditflow.demande.infrastructure.in.rest;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record DemandeRequete(
        @NotNull BigDecimal montant,
        @NotNull Integer dureeEnMois,
        @NotNull BigDecimal revenusMensuels,
        @NotNull BigDecimal chargesMensuelles) {
}
