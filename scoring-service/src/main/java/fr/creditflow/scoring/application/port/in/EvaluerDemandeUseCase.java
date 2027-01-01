package fr.creditflow.scoring.application.port.in;

import fr.creditflow.scoring.domain.Evaluation;

public interface EvaluerDemandeUseCase {

    Evaluation evaluer(DemandeAEvaluer demande);
}
