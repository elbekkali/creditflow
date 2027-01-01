package fr.creditflow.demande.domain;

public class DecisionImpossibleException extends RuntimeException {

    public DecisionImpossibleException() {
        super("Seule une demande à étudier peut être acceptée ou refusée");
    }
}
