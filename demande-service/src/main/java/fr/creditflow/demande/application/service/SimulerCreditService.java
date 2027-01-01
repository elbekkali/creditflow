package fr.creditflow.demande.application.service;

import fr.creditflow.demande.application.port.in.SimulerCreditUseCase;
import fr.creditflow.demande.domain.Simulation;
import java.math.BigDecimal;

public class SimulerCreditService implements SimulerCreditUseCase {

    private final BigDecimal tauxAnnuel;

    public SimulerCreditService(BigDecimal tauxAnnuel) {
        this.tauxAnnuel = tauxAnnuel;
    }

    @Override
    public Simulation simuler(BigDecimal montant, int dureeEnMois) {
        return Simulation.calculer(montant, dureeEnMois, tauxAnnuel);
    }
}
