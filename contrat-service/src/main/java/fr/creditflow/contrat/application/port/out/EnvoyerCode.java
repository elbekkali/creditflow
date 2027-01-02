package fr.creditflow.contrat.application.port.out;

import java.util.UUID;

public interface EnvoyerCode {

    void envoyer(UUID idContrat, String code);
}
