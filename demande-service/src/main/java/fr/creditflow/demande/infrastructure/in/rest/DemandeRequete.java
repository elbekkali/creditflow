package fr.creditflow.demande.infrastructure.in.rest;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record DemandeRequete(
        @Schema(example = "10000") @NotNull BigDecimal montant,
        @Schema(example = "48") @NotNull Integer dureeEnMois,
        @Schema(example = "2500") @NotNull BigDecimal revenusMensuels,
        @Schema(example = "600") @NotNull BigDecimal chargesMensuelles) {
}
