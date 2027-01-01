package fr.creditflow.demande.infrastructure.in.rest;

import fr.creditflow.demande.domain.DecisionConseiller;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DecisionRequete(
        @NotNull DecisionConseiller decision,
        @Size(max = 500) String motif) {
}
