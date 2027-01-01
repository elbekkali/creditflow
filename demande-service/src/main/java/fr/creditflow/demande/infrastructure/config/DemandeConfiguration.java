package fr.creditflow.demande.infrastructure.config;

import fr.creditflow.demande.application.port.in.ConsulterDemandeUseCase;
import fr.creditflow.demande.application.port.in.SoumettreDemandeUseCase;
import fr.creditflow.demande.application.port.out.DemandeRepository;
import fr.creditflow.demande.application.port.out.PublierEvenement;
import fr.creditflow.demande.application.service.ConsulterDemandeService;
import fr.creditflow.demande.application.service.SoumettreDemandeService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemandeConfiguration {

    @Bean
    SoumettreDemandeUseCase soumettreDemandeUseCase(
            DemandeRepository demandeRepository, PublierEvenement publierEvenement) {
        return new SoumettreDemandeService(demandeRepository, publierEvenement);
    }

    @Bean
    ConsulterDemandeUseCase consulterDemandeUseCase(DemandeRepository demandeRepository) {
        return new ConsulterDemandeService(demandeRepository);
    }
}
