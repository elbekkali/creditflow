package fr.creditflow.demande.infrastructure.config;

import fr.creditflow.demande.application.port.in.ListerDemandesUseCase;
import fr.creditflow.demande.application.port.out.RechercherDemandes;
import fr.creditflow.demande.application.service.ListerDemandesService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ListeDemandesConfiguration {

    @Bean
    ListerDemandesUseCase listerDemandesUseCase(RechercherDemandes rechercherDemandes) {
        return new ListerDemandesService(rechercherDemandes);
    }
}
