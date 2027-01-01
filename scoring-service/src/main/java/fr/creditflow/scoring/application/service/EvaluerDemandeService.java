package fr.creditflow.scoring.application.service;

import fr.creditflow.scoring.application.port.in.DemandeAEvaluer;
import fr.creditflow.scoring.application.port.in.EvaluerDemandeUseCase;
import fr.creditflow.scoring.application.port.out.ConsulterFicp;
import fr.creditflow.scoring.application.port.out.DossierScoring;
import fr.creditflow.scoring.application.port.out.DossierScoringRepository;
import fr.creditflow.scoring.application.port.out.PublierScoringTermine;
import fr.creditflow.scoring.domain.Decision;
import fr.creditflow.scoring.domain.Evaluation;
import fr.creditflow.scoring.domain.ReglesOctroi;
import fr.creditflow.scoring.domain.ScoringTermine;
import fr.creditflow.scoring.domain.TauxEndettement;
import java.time.Instant;

public class EvaluerDemandeService implements EvaluerDemandeUseCase {

    private final ConsulterFicp consulterFicp;
    private final ReglesOctroi reglesOctroi;
    private final DossierScoringRepository dossierRepository;
    private final PublierScoringTermine publierScoringTermine;

    public EvaluerDemandeService(
            ConsulterFicp consulterFicp,
            ReglesOctroi reglesOctroi,
            DossierScoringRepository dossierRepository,
            PublierScoringTermine publierScoringTermine) {
        this.consulterFicp = consulterFicp;
        this.reglesOctroi = reglesOctroi;
        this.dossierRepository = dossierRepository;
        this.publierScoringTermine = publierScoringTermine;
    }

    @Override
    public Decision evaluer(DemandeAEvaluer demande) {
        TauxEndettement taux = TauxEndettement.calculer(
                demande.revenusMensuels(),
                demande.chargesMensuelles(),
                demande.mensualite());
        boolean fiche = consulterFicp.estFiche(demande.idDemande());
        Decision decision = reglesOctroi.decider(new Evaluation(taux, fiche));
        dossierRepository.enregistrer(
                new DossierScoring(Instant.now(), demande, reglesOctroi, decision));
        publierScoringTermine.publier(ScoringTermine.depuis(demande.idDemande(), decision));
        return decision;
    }
}
