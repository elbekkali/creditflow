package fr.creditflow.scoring.infrastructure.config;

import fr.creditflow.scoring.application.port.in.ConsulterDossierUseCase;
import fr.creditflow.scoring.application.port.out.TrouverDossierScoring;
import fr.creditflow.scoring.application.service.ConsulterDossierService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultationConfiguration {

    @Bean
    ConsulterDossierUseCase consulterDossierUseCase(TrouverDossierScoring trouverDossier) {
        return new ConsulterDossierService(trouverDossier);
    }
}
