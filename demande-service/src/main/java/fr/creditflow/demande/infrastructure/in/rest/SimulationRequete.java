package fr.creditflow.demande.infrastructure.in.rest;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record SimulationRequete(
        @Schema(example = "10000") @NotNull BigDecimal montant,
        @Schema(example = "48") @NotNull Integer dureeEnMois) {
}
