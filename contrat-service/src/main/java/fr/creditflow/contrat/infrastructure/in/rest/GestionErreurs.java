package fr.creditflow.contrat.infrastructure.in.rest;

import fr.creditflow.contrat.domain.ContratIntrouvableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(ContratIntrouvableException.class)
    ProblemDetail contratIntrouvable(ContratIntrouvableException erreur) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, erreur.getMessage());
    }
}
