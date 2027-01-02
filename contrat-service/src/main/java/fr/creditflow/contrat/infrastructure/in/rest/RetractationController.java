package fr.creditflow.contrat.infrastructure.in.rest;

import fr.creditflow.contrat.application.port.in.SeRetracterUseCase;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RetractationController {

    private final SeRetracterUseCase seRetracter;

    public RetractationController(SeRetracterUseCase seRetracter) {
        this.seRetracter = seRetracter;
    }

    @PostMapping("/contrats/{id}/retractation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void seRetracter(@PathVariable UUID id) {
        seRetracter.seRetracter(id);
    }
}
