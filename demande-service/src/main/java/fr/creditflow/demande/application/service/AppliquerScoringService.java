package fr.creditflow.demande.application.service;

import fr.creditflow.demande.application.port.in.AppliquerScoringUseCase;
import fr.creditflow.demande.application.port.in.SimulerCreditUseCase;
import fr.creditflow.demande.application.port.out.DemandeRepository;
import fr.creditflow.demande.application.port.out.PublierDecision;
import fr.creditflow.demande.domain.AvisScoring;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.DemandeIntrouvableException;
import fr.creditflow.demande.domain.StatutDemande;
import java.util.UUID;

public class AppliquerScoringService implements AppliquerScoringUseCase {

    private final DemandeRepository demandeRepository;
    private final PublierDecision publierDecision;
    private final EvenementsDecision evenements;

    public AppliquerScoringService(
            DemandeRepository demandeRepository,
            PublierDecision publierDecision,
            SimulerCreditUseCase simulerCredit) {
        this.demandeRepository = demandeRepository;
        this.publierDecision = publierDecision;
        this.evenements = new EvenementsDecision(simulerCredit);
    }

    @Override
    public void appliquer(UUID idDemande, AvisScoring avis, String motif) {
        Demande demande = demandeRepository.trouverParId(idDemande)
                .orElseThrow(DemandeIntrouvableException::new);
        if (demande.statut() != StatutDemande.SOUMISE) {
            return;
        }
        demande.appliquerAvis(avis, motif);
        demandeRepository.enregistrer(demande);
        evenements.depuis(demande).ifPresent(publierDecision::publier);
    }
}
