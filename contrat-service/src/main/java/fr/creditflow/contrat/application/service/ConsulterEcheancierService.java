package fr.creditflow.contrat.application.service;

import fr.creditflow.contrat.application.port.in.ConsulterEcheancierUseCase;
import fr.creditflow.contrat.application.port.out.ContratRepository;
import fr.creditflow.contrat.domain.Contrat;
import fr.creditflow.contrat.domain.ContratIntrouvableException;
import fr.creditflow.contrat.domain.Echeance;
import java.util.List;
import java.util.UUID;

public class ConsulterEcheancierService implements ConsulterEcheancierUseCase {

    private final ContratRepository contratRepository;

    public ConsulterEcheancierService(ContratRepository contratRepository) {
        this.contratRepository = contratRepository;
    }

    @Override
    public List<Echeance> consulterEcheancier(UUID idContrat) {
        Contrat contrat = contratRepository.trouverParId(idContrat)
                .orElseThrow(ContratIntrouvableException::new);
        return contrat.echeancier();
    }
}
