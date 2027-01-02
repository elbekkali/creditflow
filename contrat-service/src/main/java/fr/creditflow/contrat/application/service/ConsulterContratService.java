package fr.creditflow.contrat.application.service;

import fr.creditflow.contrat.application.port.in.ConsulterContratUseCase;
import fr.creditflow.contrat.application.port.out.ContratRepository;
import fr.creditflow.contrat.domain.Contrat;
import fr.creditflow.contrat.domain.ContratIntrouvableException;
import java.util.UUID;

public class ConsulterContratService implements ConsulterContratUseCase {

    private final ContratRepository contratRepository;

    public ConsulterContratService(ContratRepository contratRepository) {
        this.contratRepository = contratRepository;
    }

    @Override
    public Contrat consulterParDemande(UUID idDemande) {
        return contratRepository.trouverParDemande(idDemande)
                .orElseThrow(ContratIntrouvableException::new);
    }
}
