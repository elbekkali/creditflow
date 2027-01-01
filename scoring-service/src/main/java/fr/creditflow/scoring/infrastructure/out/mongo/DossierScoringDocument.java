package fr.creditflow.scoring.infrastructure.out.mongo;

import fr.creditflow.scoring.domain.Avis;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("dossiers_scoring")
record DossierScoringDocument(
        @Id String idDemande,
        Instant date,
        Donnees donnees,
        Regles regles,
        Avis avis,
        String motif) {

    record Donnees(
            BigDecimal revenusMensuels,
            BigDecimal chargesMensuelles,
            BigDecimal mensualite,
            BigDecimal tauxEndettement,
            boolean ficheAuFicp) {
    }

    record Regles(BigDecimal seuil, BigDecimal plafond) {
    }
}
