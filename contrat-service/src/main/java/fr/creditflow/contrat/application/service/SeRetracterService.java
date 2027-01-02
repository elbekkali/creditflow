package fr.creditflow.contrat.application.service;

import fr.creditflow.contrat.application.port.in.SeRetracterUseCase;
import fr.creditflow.contrat.application.port.out.ContratRepository;
import fr.creditflow.contrat.application.port.out.Horloge;
import fr.creditflow.contrat.domain.Contrat;
import fr.creditflow.contrat.domain.ContratIntrouvableException;
import java.util.UUID;

public class SeRetracterService implements SeRetracterUseCase {

    private final ContratRepository contratRepository;
    private final Horloge horloge;

    public SeRetracterService(ContratRepository contratRepository, Horloge horloge) {
        this.contratRepository = contratRepository;
        this.horloge = horloge;
    }

    @Override
    public void seRetracter(UUID idContrat) {
        Contrat contrat = contratRepository.trouverParId(idContrat)
                .orElseThrow(ContratIntrouvableException::new);
        contrat.seRetracter(horloge.maintenant());
        contratRepository.enregistrer(contrat);
    }
}
