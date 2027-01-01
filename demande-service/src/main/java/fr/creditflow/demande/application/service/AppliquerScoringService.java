package fr.creditflow.demande.application.service;

import fr.creditflow.demande.application.port.in.AppliquerScoringUseCase;
import fr.creditflow.demande.application.port.out.DemandeRepository;
import fr.creditflow.demande.domain.AvisScoring;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.DemandeIntrouvableException;
import fr.creditflow.demande.domain.StatutDemande;
import java.util.UUID;

public class AppliquerScoringService implements AppliquerScoringUseCase {

    private final DemandeRepository demandeRepository;

    public AppliquerScoringService(DemandeRepository demandeRepository) {
        this.demandeRepository = demandeRepository;
    }

    @Override
    public void appliquer(UUID idDemande, AvisScoring avis) {
        Demande demande = demandeRepository.trouverParId(idDemande)
                .orElseThrow(DemandeIntrouvableException::new);
        if (demande.statut() != StatutDemande.SOUMISE) {
            return;
        }

        switch (avis) {
            case FAVORABLE -> demande.accepter();
            case A_ETUDIER -> demande.mettreAEtude();
            case DEFAVORABLE -> demande.refuser();
        }
        
        demandeRepository.enregistrer(demande);
    }
}
