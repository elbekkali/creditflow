package fr.creditflow.demande.infrastructure.in.rest;
import io.swagger.v3.oas.annotations.Operation;
import fr.creditflow.demande.domain.Simulation;
import fr.creditflow.demande.application.port.in.SimulerCreditUseCase;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

@RestController
@RequestMapping("/simulations")
public class SimulationController {

    private final SimulerCreditUseCase simulerCredit;

    public SimulationController(SimulerCreditUseCase simulerCredit) {
        this.simulerCredit = simulerCredit;
    }

    @Operation(summary = "Simuler un crédit : mensualité et coût total")
    @ApiResponse(responseCode = "200", description = "Simulation calculée")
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
