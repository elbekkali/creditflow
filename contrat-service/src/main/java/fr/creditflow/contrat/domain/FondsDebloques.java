package fr.creditflow.contrat.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record FondsDebloques(
        UUID idEvenement,
        Instant date,
        UUID idDemande,
        UUID idContrat,
        BigDecimal montant) {

    public static FondsDebloques depuis(Contrat contrat) {
        return new FondsDebloques(UUID.randomUUID(), contrat.dateDeblocage(),
                contrat.idDemande(), contrat.id(), contrat.montant());
    }
}
