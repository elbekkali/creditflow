package fr.creditflow.demande.domain;

public class DemandeIntrouvableException extends RuntimeException {

    public DemandeIntrouvableException() {
        super("Cette demande n'existe pas");
    }
}
