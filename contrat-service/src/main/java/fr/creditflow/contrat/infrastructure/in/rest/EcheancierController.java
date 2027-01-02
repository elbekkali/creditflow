package fr.creditflow.contrat.infrastructure.in.rest;

import fr.creditflow.contrat.application.port.in.ConsulterEcheancierUseCase;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EcheancierController {

    private final ConsulterEcheancierUseCase consulterEcheancier;

    public EcheancierController(ConsulterEcheancierUseCase consulterEcheancier) {
        this.consulterEcheancier = consulterEcheancier;
    }

    @GetMapping("/contrats/{id}/echeancier")
    public List<EcheanceReponse> consulter(@PathVariable UUID id) {
        return consulterEcheancier.consulterEcheancier(id).stream()
                .map(EcheanceReponse::depuis)
                .toList();
    }
}
