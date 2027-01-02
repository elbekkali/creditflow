package fr.creditflow.contrat.application.port.in;

import fr.creditflow.contrat.domain.Echeance;
import java.util.List;
import java.util.UUID;

public interface ConsulterEcheancierUseCase {

    List<Echeance> consulterEcheancier(UUID idContrat);
}
