package fr.creditflow.demande.infrastructure.out.memoire;

import fr.creditflow.demande.application.port.out.DemandeRepository;
import fr.creditflow.demande.domain.Demande;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class DemandeRepositoryMemoire implements DemandeRepository {

    private final Map<UUID, Demande> demandes = new ConcurrentHashMap<>();

    @Override
    public void enregistrer(Demande demande) {
        demandes.put(demande.id(), demande);
    }

    @Override
    public Optional<Demande> trouverParId(UUID id) {
        return Optional.ofNullable(demandes.get(id));
    }
}
