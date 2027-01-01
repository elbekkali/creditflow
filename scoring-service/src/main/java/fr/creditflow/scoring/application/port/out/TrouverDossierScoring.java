package fr.creditflow.scoring.application.port.out;

import java.util.Optional;
import java.util.UUID;

public interface TrouverDossierScoring {

    Optional<DossierScoring> trouver(UUID idDemande);
}
