package fr.creditflow.contrat.infrastructure.in.kafka;

import java.math.BigDecimal;
import java.util.UUID;

record DemandeAccepteeMessage(
        UUID idEvenement,
        UUID idDemande,
        BigDecimal montant,
        int dureeEnMois,
        BigDecimal tauxAnnuel,
        BigDecimal mensualite) {
}
