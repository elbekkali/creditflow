package fr.creditflow.demande.application.port.in;

import fr.creditflow.demande.domain.Demande;
import java.util.UUID;

public interface ConsulterDemandeUseCase {

    Demande consulter(UUID id);
}
