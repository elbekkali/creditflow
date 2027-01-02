package fr.creditflow.contrat.application.port.in;

import java.util.UUID;

public interface SignerContratUseCase {

    void signer(UUID idContrat, String code);
}
