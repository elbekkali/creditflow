package fr.creditflow.contrat.infrastructure.in.rest;

import fr.creditflow.contrat.application.port.in.ConsulterContratUseCase;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/contrats")
public class ContratController {

    private final ConsulterContratUseCase consulterContrat;

    public ContratController(ConsulterContratUseCase consulterContrat) {
        this.consulterContrat = consulterContrat;
    }

    @GetMapping
    public ContratReponse consulter(@RequestParam UUID idDemande) {
        return ContratReponse.depuis(consulterContrat.consulterParDemande(idDemande));
    }
}
