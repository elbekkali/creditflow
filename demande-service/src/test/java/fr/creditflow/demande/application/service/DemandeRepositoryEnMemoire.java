package fr.creditflow.demande.application.service;

import fr.creditflow.demande.application.port.out.DemandeRepository;
import fr.creditflow.demande.domain.Demande;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

class DemandeRepositoryEnMemoire implements DemandeRepository {

    private final Map<UUID, Demande> demandes = new HashMap<>();

    @Override
    public void enregistrer(Demande demande) {
        demandes.put(demande.id(), demande);
    }

    @Override
    public Optional<Demande> trouverParId(UUID id) {
        return Optional.ofNullable(demandes.get(id));
    }

    int nombre() {
        return demandes.size();
    }
}
