package fr.creditflow.demande.application.service;

import fr.creditflow.demande.application.port.in.DeciderDemandeUseCase;
import fr.creditflow.demande.application.port.in.SimulerCreditUseCase;
import fr.creditflow.demande.application.port.out.DemandeRepository;
import fr.creditflow.demande.application.port.out.PublierDecision;
import fr.creditflow.demande.domain.DecisionConseiller;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.DemandeIntrouvableException;
import java.util.UUID;

public class DeciderDemandeService implements DeciderDemandeUseCase {

    private final DemandeRepository demandeRepository;
    private final PublierDecision publierDecision;
    private final EvenementsDecision evenements;

    public DeciderDemandeService(
            DemandeRepository demandeRepository,
            PublierDecision publierDecision,
            SimulerCreditUseCase simulerCredit) {
        this.demandeRepository = demandeRepository;
        this.publierDecision = publierDecision;
        this.evenements = new EvenementsDecision(simulerCredit);
    }

    @Override
    public void decider(UUID idDemande, DecisionConseiller decision, String motif) {
        Demande demande = demandeRepository.trouverParId(idDemande)
                .orElseThrow(DemandeIntrouvableException::new);
        demande.decider(decision, motif);
        demandeRepository.enregistrer(demande);
        evenements.depuis(demande).ifPresent(publierDecision::publier);
    }
}
