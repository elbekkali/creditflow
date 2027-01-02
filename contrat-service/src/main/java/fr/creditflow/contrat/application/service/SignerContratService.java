package fr.creditflow.contrat.application.service;

import fr.creditflow.contrat.application.port.in.SignerContratUseCase;
import fr.creditflow.contrat.application.port.out.ContratRepository;
import fr.creditflow.contrat.application.port.out.Horloge;
import fr.creditflow.contrat.domain.Contrat;
import fr.creditflow.contrat.domain.ContratIntrouvableException;
import java.util.UUID;

public class SignerContratService implements SignerContratUseCase {

    private final ContratRepository contratRepository;
    private final Horloge horloge;

    public SignerContratService(ContratRepository contratRepository, Horloge horloge) {
        this.contratRepository = contratRepository;
        this.horloge = horloge;
    }

    @Override
    public void signer(UUID idContrat, String code) {
        Contrat contrat = contratRepository.trouverParId(idContrat)
                .orElseThrow(ContratIntrouvableException::new);
        contrat.signer(code, horloge.maintenant());
        contratRepository.enregistrer(contrat);
    }
}
