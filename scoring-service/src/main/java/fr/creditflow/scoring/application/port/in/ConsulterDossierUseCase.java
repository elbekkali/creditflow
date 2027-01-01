package fr.creditflow.scoring.application.port.in;

import fr.creditflow.scoring.application.port.out.DossierScoring;
import java.util.UUID;

public interface ConsulterDossierUseCase {

    DossierScoring consulter(UUID idDemande);
}
