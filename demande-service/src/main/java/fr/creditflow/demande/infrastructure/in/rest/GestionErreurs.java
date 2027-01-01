package fr.creditflow.demande.infrastructure.in.rest;

import fr.creditflow.demande.domain.DecisionImpossibleException;
import fr.creditflow.demande.domain.DemandeIntrouvableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail saisieInvalide(IllegalArgumentException erreur) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, erreur.getMessage());
    }

    @ExceptionHandler(DemandeIntrouvableException.class)
    ProblemDetail demandeIntrouvable(DemandeIntrouvableException erreur) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, erreur.getMessage());
    }

    @ExceptionHandler(DecisionImpossibleException.class)
    ProblemDetail decisionImpossible(DecisionImpossibleException erreur) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, erreur.getMessage());
    }
}
