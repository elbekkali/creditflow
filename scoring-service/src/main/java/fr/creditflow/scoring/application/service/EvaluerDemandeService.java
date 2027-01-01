package fr.creditflow.scoring.application.service;

import fr.creditflow.scoring.application.port.in.DemandeAEvaluer;
import fr.creditflow.scoring.application.port.in.EvaluerDemandeUseCase;
import fr.creditflow.scoring.application.port.out.ConsulterFicp;
import fr.creditflow.scoring.domain.Decision;
import fr.creditflow.scoring.domain.Evaluation;
import fr.creditflow.scoring.domain.ReglesOctroi;
import fr.creditflow.scoring.domain.TauxEndettement;

public class EvaluerDemandeService implements EvaluerDemandeUseCase {

    private final ConsulterFicp consulterFicp;
    private final ReglesOctroi reglesOctroi;

    public EvaluerDemandeService(ConsulterFicp consulterFicp, ReglesOctroi reglesOctroi) {
        this.consulterFicp = consulterFicp;
        this.reglesOctroi = reglesOctroi;
    }

    @Override
    public Decision evaluer(DemandeAEvaluer demande) {
        TauxEndettement taux = TauxEndettement.calculer(
                demande.revenusMensuels(),
                demande.chargesMensuelles(),
                demande.mensualite());
        boolean fiche = consulterFicp.estFiche(demande.idDemande());
        Evaluation evaluation = new Evaluation(taux, fiche);
        return reglesOctroi.decider(evaluation);
    }
}
