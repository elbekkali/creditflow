package fr.creditflow.demande.infrastructure.in.rest;

import fr.creditflow.demande.domain.StatutDemande;
import java.math.BigDecimal;
import java.util.UUID;

public record DetailDemandeReponse(
        UUID id,
        StatutDemande statut,
        BigDecimal montant,
        int dureeEnMois,
        String motifDecision) {
}
