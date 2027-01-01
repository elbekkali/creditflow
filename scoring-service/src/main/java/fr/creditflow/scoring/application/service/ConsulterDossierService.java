package fr.creditflow.scoring.application.service;

import fr.creditflow.scoring.application.port.in.ConsulterDossierUseCase;
import fr.creditflow.scoring.application.port.out.DossierScoring;
import fr.creditflow.scoring.application.port.out.TrouverDossierScoring;
import fr.creditflow.scoring.domain.DossierIntrouvableException;
import java.util.UUID;

public class ConsulterDossierService implements ConsulterDossierUseCase {

    private final TrouverDossierScoring trouverDossier;

    public ConsulterDossierService(TrouverDossierScoring trouverDossier) {
        this.trouverDossier = trouverDossier;
    }

    @Override
    public DossierScoring consulter(UUID idDemande) {
        return trouverDossier.trouver(idDemande)
            .orElseThrow(DossierIntrouvableException::new);
    }
}
