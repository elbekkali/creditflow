package fr.creditflow.contrat.application.port.in;

import java.math.BigDecimal;
import java.util.UUID;

public record CreerContratCommande(
        UUID idDemande,
        BigDecimal montant,
        int dureeEnMois,
        BigDecimal tauxAnnuel,
        BigDecimal mensualite) {
}
