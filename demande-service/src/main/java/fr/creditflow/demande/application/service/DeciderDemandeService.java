package fr.creditflow.demande.application.service;

import fr.creditflow.demande.application.port.in.DeciderDemandeUseCase;
import fr.creditflow.demande.application.port.out.DemandeRepository;
import fr.creditflow.demande.application.port.out.PublierDecision;
import fr.creditflow.demande.domain.DecisionConseiller;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.DemandeAcceptee;
import fr.creditflow.demande.domain.DemandeIntrouvableException;
import fr.creditflow.demande.domain.DemandeRefusee;
import fr.creditflow.demande.domain.EvenementDecision;
import java.util.UUID;

public class DeciderDemandeService implements DeciderDemandeUseCase {

    private final DemandeRepository demandeRepository;
    private final PublierDecision publierDecision;

    public DeciderDemandeService(
            DemandeRepository demandeRepository, PublierDecision publierDecision) {
        this.demandeRepository = demandeRepository;
        this.publierDecision = publierDecision;
    }

    @Override
    public void decider(UUID idDemande, DecisionConseiller decision, String motif) {
        Demande demande = demandeRepository.trouverParId(idDemande)
                .orElseThrow(DemandeIntrouvableException::new);
        demande.decider(decision, motif);
        demandeRepository.enregistrer(demande);
        publierDecision.publier(versEvenement(demande, decision));
    }

    private EvenementDecision versEvenement(Demande demande, DecisionConseiller decision) {
        return switch (decision) {
            case ACCEPTER -> DemandeAcceptee.depuis(demande);
            case REFUSER -> DemandeRefusee.depuis(demande);
        };
    }
}
