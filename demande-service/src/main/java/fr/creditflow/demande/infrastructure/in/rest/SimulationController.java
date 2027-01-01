package fr.creditflow.demande.infrastructure.in.rest;
import fr.creditflow.demande.domain.Simulation;
import fr.creditflow.demande.application.port.in.SimulerCreditUseCase;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/simulations")
public class SimulationController {

    private final SimulerCreditUseCase simulerCredit;

    public SimulationController(SimulerCreditUseCase simulerCredit) {
        this.simulerCredit = simulerCredit;
    }

    @PostMapping
    public SimulationReponse simuler(@Valid @RequestBody SimulationRequete requete) {
        Simulation simulation = simulerCredit.simuler(requete.montant(), requete.dureeEnMois());
        return new SimulationReponse(
                simulation.montant(),
                simulation.dureeEnMois(),
                simulation.tauxAnnuel(),
                simulation.mensualite(),
                simulation.coutTotal());
    }
}
