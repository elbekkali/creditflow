package fr.creditflow.contrat.domain;

public class CodeSignatureInvalideException extends RuntimeException {

    public CodeSignatureInvalideException() {
        super("Le code de signature est invalide");
    }
}
