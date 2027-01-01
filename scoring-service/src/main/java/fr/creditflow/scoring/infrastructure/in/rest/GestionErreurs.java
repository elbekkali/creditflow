package fr.creditflow.scoring.infrastructure.in.rest;

import fr.creditflow.scoring.domain.DossierIntrouvableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(DossierIntrouvableException.class)
    ProblemDetail dossierIntrouvable(DossierIntrouvableException erreur) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, erreur.getMessage());
    }
}
