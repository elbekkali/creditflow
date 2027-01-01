package fr.creditflow.scoring.application.port.out;

public interface DossierScoringRepository {

    void enregistrer(DossierScoring dossier);
}
