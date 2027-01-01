package fr.creditflow.demande.infrastructure.in.rest;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record SimulationRequete(@NotNull BigDecimal montant, @NotNull Integer dureeEnMois) {
}
