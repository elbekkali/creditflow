package fr.creditflow.contrat.application.port.in;

import java.util.UUID;

public interface DemanderCodeSignatureUseCase {

    void demanderCode(UUID idContrat);
}
