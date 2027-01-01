package fr.creditflow.demande.application.port.in;

import fr.creditflow.demande.domain.DecisionConseiller;
import java.util.UUID;

public interface DeciderDemandeUseCase {

    void decider(UUID idDemande, DecisionConseiller decision, String motif);
}
