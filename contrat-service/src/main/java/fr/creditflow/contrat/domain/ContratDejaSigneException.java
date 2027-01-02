package fr.creditflow.contrat.domain;

public class ContratDejaSigneException extends RuntimeException {

    public ContratDejaSigneException() {
        super("Le contrat est déjà signé");
    }
}
