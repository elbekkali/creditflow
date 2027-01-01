package fr.creditflow.demande.application.service;

import fr.creditflow.demande.application.port.in.ConsulterDemandeUseCase;
import fr.creditflow.demande.application.port.out.DemandeRepository;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.DemandeIntrouvableException;
import java.util.UUID;

public class ConsulterDemandeService implements ConsulterDemandeUseCase {

    private final DemandeRepository demandeRepository;

    public ConsulterDemandeService(DemandeRepository demandeRepository) {
        this.demandeRepository = demandeRepository;
    }

    @Override
    public Demande consulter(UUID id) {
        return demandeRepository.trouverParId(id)
                .orElseThrow(DemandeIntrouvableException::new);
    }
}
