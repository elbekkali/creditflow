package fr.creditflow.scoring.infrastructure.in.rest;

import fr.creditflow.scoring.application.port.in.ConsulterDossierUseCase;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/scorings")
public class ScoringController {

    private final ConsulterDossierUseCase consulterDossier;

    public ScoringController(ConsulterDossierUseCase consulterDossier) {
        this.consulterDossier = consulterDossier;
    }

    @GetMapping("/{idDemande}")
    public DossierScoringReponse consulter(@PathVariable UUID idDemande) {
        return DossierScoringReponse.depuis(consulterDossier.consulter(idDemande));
    }
}
