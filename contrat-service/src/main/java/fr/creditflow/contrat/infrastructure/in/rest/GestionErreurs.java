package fr.creditflow.contrat.infrastructure.in.rest;

import fr.creditflow.contrat.domain.CodeSignatureInvalideException;
import fr.creditflow.contrat.domain.ContratDejaSigneException;
import fr.creditflow.contrat.domain.ContratIntrouvableException;
import fr.creditflow.contrat.domain.RetractationImpossibleException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(CodeSignatureInvalideException.class)
    ProblemDetail codeInvalide(CodeSignatureInvalideException erreur) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, erreur.getMessage());
    }

    @ExceptionHandler(ContratDejaSigneException.class)
    ProblemDetail contratDejaSigne(ContratDejaSigneException erreur) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, erreur.getMessage());
    }

    @ExceptionHandler(RetractationImpossibleException.class)
    ProblemDetail retractationImpossible(RetractationImpossibleException erreur) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, erreur.getMessage());
    }

    @ExceptionHandler(ContratIntrouvableException.class)
    ProblemDetail contratIntrouvable(ContratIntrouvableException erreur) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, erreur.getMessage());
    }
}
