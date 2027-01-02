package fr.creditflow.demande.application.port.in;

import fr.creditflow.demande.domain.AvisScoring;
import java.util.UUID;

public interface AppliquerScoringUseCase {

    void appliquer(UUID idDemande, AvisScoring avis, String motif);
}
