package fr.creditflow.scoring.infrastructure.out.mongo;

import fr.creditflow.scoring.application.port.in.DemandeAEvaluer;
import fr.creditflow.scoring.application.port.out.DossierScoring;
import fr.creditflow.scoring.application.port.out.DossierScoringRepository;
import fr.creditflow.scoring.domain.Decision;
import fr.creditflow.scoring.domain.ReglesOctroi;
import org.springframework.stereotype.Component;

@Component
public class DossierScoringRepositoryMongo implements DossierScoringRepository {

    private final DossierScoringSpringRepository springRepository;

    DossierScoringRepositoryMongo(DossierScoringSpringRepository springRepository) {
        this.springRepository = springRepository;
    }

    @Override
    public void enregistrer(DossierScoring dossier) {
        springRepository.save(versDocument(dossier));
    }

    private DossierScoringDocument versDocument(DossierScoring dossier) {
        DemandeAEvaluer demande = dossier.demande();
        ReglesOctroi regles = dossier.regles();
        Decision decision = dossier.decision();

        var donnees = new DossierScoringDocument.Donnees(
                demande.revenusMensuels(),
                demande.chargesMensuelles(),
                demande.mensualite(),
                decision.evaluation().tauxEndettement().pourcentage(),
                decision.evaluation().ficheAuFicp());

        var reglesDocument = new DossierScoringDocument.Regles(
                regles.seuil(),
                regles.plafond());

        return new DossierScoringDocument(
                demande.idDemande().toString(),
                dossier.date(),
                donnees,
                reglesDocument,
                decision.avis(),
                decision.motif());
            }
}
