package fr.creditflow.contrat.application.port.in;

import fr.creditflow.contrat.domain.Contrat;
import java.util.UUID;

public interface ConsulterContratUseCase {

    Contrat consulterParDemande(UUID idDemande);
}
