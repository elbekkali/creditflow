package fr.creditflow.scoring.application.service;

import fr.creditflow.scoring.application.port.in.DemandeAEvaluer;
import fr.creditflow.scoring.application.port.in.EvaluerDemandeUseCase;
import fr.creditflow.scoring.application.port.out.ConsulterFicp;
import fr.creditflow.scoring.domain.Evaluation;
import fr.creditflow.scoring.domain.TauxEndettement;

public class EvaluerDemandeService implements EvaluerDemandeUseCase {

    private final ConsulterFicp consulterFicp;

    public EvaluerDemandeService(ConsulterFicp consulterFicp) {
        this.consulterFicp = consulterFicp;
    }

    @Override
    public Evaluation evaluer(DemandeAEvaluer demande) {
        TauxEndettement taux = TauxEndettement.calculer(
                demande.revenusMensuels(),
                demande.chargesMensuelles(),
                demande.mensualite());
        boolean fiche = consulterFicp.estFiche(demande.idDemande());
        return new Evaluation(taux, fiche);
    }
}
