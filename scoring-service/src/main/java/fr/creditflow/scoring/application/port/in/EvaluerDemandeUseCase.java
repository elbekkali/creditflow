package fr.creditflow.scoring.application.port.in;

import fr.creditflow.scoring.domain.Decision;

public interface EvaluerDemandeUseCase {

    Decision evaluer(DemandeAEvaluer demande);
}
