package fr.creditflow.contrat.application.service;

import fr.creditflow.contrat.application.port.in.DemanderCodeSignatureUseCase;
import fr.creditflow.contrat.application.port.out.ContratRepository;
import fr.creditflow.contrat.application.port.out.EnvoyerCode;
import fr.creditflow.contrat.application.port.out.GenererCode;
import fr.creditflow.contrat.domain.Contrat;
import fr.creditflow.contrat.domain.ContratIntrouvableException;
import java.util.UUID;

public class DemanderCodeSignatureService implements DemanderCodeSignatureUseCase {

    private final ContratRepository contratRepository;
    private final GenererCode genererCode;
    private final EnvoyerCode envoyerCode;

    public DemanderCodeSignatureService(
            ContratRepository contratRepository, GenererCode genererCode, EnvoyerCode envoyerCode) {
        this.contratRepository = contratRepository;
        this.genererCode = genererCode;
        this.envoyerCode = envoyerCode;
    }

    @Override
    public void demanderCode(UUID idContrat) {
        Contrat contrat = contratRepository.trouverParId(idContrat)
                .orElseThrow(ContratIntrouvableException::new);
        String code = genererCode.generer();
        contrat.demanderSignature(code);
        contratRepository.enregistrer(contrat);
        envoyerCode.envoyer(idContrat, code);
    }
}
