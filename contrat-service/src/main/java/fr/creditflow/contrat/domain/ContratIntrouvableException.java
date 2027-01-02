package fr.creditflow.contrat.domain;

public class ContratIntrouvableException extends RuntimeException {

    public ContratIntrouvableException() {
        super("Aucun contrat pour cette demande");
    }
}
