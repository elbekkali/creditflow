package fr.creditflow.contrat.domain;

public class DeblocageImpossibleException extends RuntimeException {

    public DeblocageImpossibleException() {
        super("Les fonds ne peuvent pas encore être débloqués");
    }
}
