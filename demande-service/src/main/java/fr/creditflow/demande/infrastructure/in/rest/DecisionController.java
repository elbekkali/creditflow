package fr.creditflow.demande.infrastructure.in.rest;

import fr.creditflow.demande.application.port.in.DeciderDemandeUseCase;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/demandes/{id}/decision")
public class DecisionController {

    private final DeciderDemandeUseCase deciderDemande;

    public DecisionController(DeciderDemandeUseCase deciderDemande) {
        this.deciderDemande = deciderDemande;
    }

    @Operation(summary = "Accepter ou refuser une demande à étudier")
    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void decider(@PathVariable UUID id, @Valid @RequestBody DecisionRequete requete) {
        deciderDemande.decider(id, requete.decision(), requete.motif());
    }
}
