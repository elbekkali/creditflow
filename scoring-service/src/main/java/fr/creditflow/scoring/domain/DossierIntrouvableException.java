package fr.creditflow.scoring.domain;

public class DossierIntrouvableException extends RuntimeException {

    public DossierIntrouvableException() {
        super("Aucun scoring pour cette demande");
    }
}
