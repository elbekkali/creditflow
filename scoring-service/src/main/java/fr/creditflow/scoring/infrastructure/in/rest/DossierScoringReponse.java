package fr.creditflow.scoring.infrastructure.in.rest;

import fr.creditflow.scoring.application.port.out.DossierScoring;
import fr.creditflow.scoring.domain.Avis;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record DossierScoringReponse(
        UUID idDemande,
        Instant date,
        BigDecimal revenusMensuels,
        BigDecimal chargesMensuelles,
        BigDecimal mensualite,
        BigDecimal tauxEndettement,
        boolean ficheAuFicp,
        BigDecimal seuil,
        BigDecimal plafond,
        Avis avis,
        String motif) {

    static DossierScoringReponse depuis(DossierScoring dossier) {
        var demande = dossier.demande();
        var decision = dossier.decision();
        return new DossierScoringReponse(
                demande.idDemande(),
                dossier.date(),
                demande.revenusMensuels(),
                demande.chargesMensuelles(),
                demande.mensualite(),
                decision.evaluation().tauxEndettement().pourcentage(),
                decision.evaluation().ficheAuFicp(),
                dossier.regles().seuil(),
                dossier.regles().plafond(),
                decision.avis(),
                decision.motif());
    }
}
