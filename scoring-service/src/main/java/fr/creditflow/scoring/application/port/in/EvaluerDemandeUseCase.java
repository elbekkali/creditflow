package fr.creditflow.scoring.application.port.in;

import fr.creditflow.scoring.domain.TauxEndettement;

public interface EvaluerDemandeUseCase {

    TauxEndettement evaluer(DemandeAEvaluer demande);
}
