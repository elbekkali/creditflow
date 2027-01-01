package fr.creditflow.scoring.infrastructure.out.mongo;

import fr.creditflow.scoring.application.port.in.DemandeAEvaluer;
import fr.creditflow.scoring.application.port.out.DossierScoring;
import fr.creditflow.scoring.application.port.out.DossierScoringRepository;
import fr.creditflow.scoring.application.port.out.TrouverDossierScoring;
import fr.creditflow.scoring.domain.Decision;
import fr.creditflow.scoring.domain.Evaluation;
import fr.creditflow.scoring.domain.ReglesOctroi;
import fr.creditflow.scoring.domain.TauxEndettement;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class DossierScoringRepositoryMongo implements DossierScoringRepository, TrouverDossierScoring {

    private final DossierScoringSpringRepository springRepository;

    DossierScoringRepositoryMongo(DossierScoringSpringRepository springRepository) {
        this.springRepository = springRepository;
    }

    @Override
    public void enregistrer(DossierScoring dossier) {
        springRepository.save(versDocument(dossier));
    }

    @Override
    public Optional<DossierScoring> trouver(UUID idDemande) {
        return springRepository.findById(idDemande.toString()).map(this::versDossier);
    }

    private DossierScoring versDossier(DossierScoringDocument document) {
        var donnees = document.donnees();
        var demande = new DemandeAEvaluer(
                UUID.fromString(document.idDemande()),
                donnees.revenusMensuels(),
                donnees.chargesMensuelles(),
                donnees.mensualite());
        var regles = new ReglesOctroi(document.regles().seuil(), document.regles().plafond());
        var evaluation = new Evaluation(
                new TauxEndettement(donnees.tauxEndettement()), donnees.ficheAuFicp());
        var decision = new Decision(document.avis(), document.motif(), evaluation);
        return new DossierScoring(document.date(), demande, regles, decision);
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
