package fr.creditflow.demande.application.port.in;

import fr.creditflow.demande.domain.Simulation;
import java.math.BigDecimal;

public interface SimulerCreditUseCase {

    Simulation simuler(BigDecimal montant, int dureeEnMois);
}
