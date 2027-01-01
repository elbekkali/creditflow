package fr.creditflow.scoring.application.service;

import fr.creditflow.scoring.application.port.in.DemandeAEvaluer;
import fr.creditflow.scoring.application.port.in.EvaluerDemandeUseCase;
import fr.creditflow.scoring.domain.TauxEndettement;

public class EvaluerDemandeService implements EvaluerDemandeUseCase {

    @Override
    public TauxEndettement evaluer(DemandeAEvaluer demande) {
        return TauxEndettement.calculer(
                demande.revenusMensuels(),
                demande.chargesMensuelles(),
                demande.mensualite());
    }
}
