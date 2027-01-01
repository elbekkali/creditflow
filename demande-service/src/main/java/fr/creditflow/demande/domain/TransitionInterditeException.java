package fr.creditflow.demande.domain;

public class TransitionInterditeException extends RuntimeException {

    public TransitionInterditeException(StatutDemande actuel, StatutDemande cible) {
        super("Une demande ne peut pas passer de " + actuel + " à " + cible);
    }
}
