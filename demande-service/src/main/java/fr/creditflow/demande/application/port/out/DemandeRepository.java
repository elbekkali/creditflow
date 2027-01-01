package fr.creditflow.demande.application.port.out;

import fr.creditflow.demande.domain.Demande;
import java.util.Optional;
import java.util.UUID;

public interface DemandeRepository {

    void enregistrer(Demande demande);

    Optional<Demande> trouverParId(UUID id);
}
