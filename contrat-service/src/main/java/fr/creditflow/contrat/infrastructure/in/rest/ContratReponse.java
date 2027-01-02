package fr.creditflow.contrat.infrastructure.in.rest;

import fr.creditflow.contrat.domain.Contrat;
import fr.creditflow.contrat.domain.StatutContrat;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ContratReponse(
        UUID id,
        UUID idDemande,
        BigDecimal montant,
        int dureeEnMois,
        BigDecimal tauxAnnuel,
        BigDecimal mensualite,
        StatutContrat statut,
        Instant dateSignature,
        LocalDate dernierJourRetractation,
        Instant dateDeblocage) {

    static ContratReponse depuis(Contrat contrat) {
        return new ContratReponse(
                contrat.id(),
                contrat.idDemande(),
                contrat.montant(),
                contrat.dureeEnMois(),
                contrat.tauxAnnuel(),
                contrat.mensualite(),
                contrat.statut(),
                contrat.dateSignature(),
                contrat.dateSignature() == null ? null : contrat.dernierJourRetractation(),
                contrat.dateDeblocage());
    }
}
