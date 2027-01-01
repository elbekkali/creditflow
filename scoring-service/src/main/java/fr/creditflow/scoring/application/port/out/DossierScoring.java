package fr.creditflow.scoring.application.port.out;

import fr.creditflow.scoring.application.port.in.DemandeAEvaluer;
import fr.creditflow.scoring.domain.Decision;
import fr.creditflow.scoring.domain.ReglesOctroi;
import java.time.Instant;

public record DossierScoring(
        Instant date,
        DemandeAEvaluer demande,
        ReglesOctroi regles,
        Decision decision) {
}
