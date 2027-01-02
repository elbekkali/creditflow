package fr.creditflow.contrat.application.port.out;

import fr.creditflow.contrat.domain.Contrat;
import java.util.Optional;
import java.util.UUID;

public interface ContratRepository {

    void enregistrer(Contrat contrat);

    Optional<Contrat> trouverParId(UUID id);

    Optional<Contrat> trouverParDemande(UUID idDemande);
}
