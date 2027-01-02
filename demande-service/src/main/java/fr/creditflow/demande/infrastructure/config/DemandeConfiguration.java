package fr.creditflow.demande.infrastructure.config;

import fr.creditflow.demande.application.port.in.AppliquerScoringUseCase;
import fr.creditflow.demande.application.port.in.ConsulterDemandeUseCase;
import fr.creditflow.demande.application.port.in.SimulerCreditUseCase;
import fr.creditflow.demande.application.port.in.SoumettreDemandeUseCase;
import fr.creditflow.demande.application.port.out.DemandeRepository;
import fr.creditflow.demande.application.port.out.PublierDecision;
import fr.creditflow.demande.application.port.out.PublierEvenement;
import fr.creditflow.demande.application.service.AppliquerScoringService;
import fr.creditflow.demande.application.service.ConsulterDemandeService;
import fr.creditflow.demande.application.service.SoumettreDemandeService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemandeConfiguration {

    @Bean
    AppliquerScoringUseCase appliquerScoringUseCase(
            DemandeRepository demandeRepository,
            PublierDecision publierDecision,
            SimulerCreditUseCase simulerCredit) {
        return new AppliquerScoringService(demandeRepository, publierDecision, simulerCredit);
    }

    @Bean
    SoumettreDemandeUseCase soumettreDemandeUseCase(
            DemandeRepository demandeRepository,
            PublierEvenement publierEvenement,
            SimulerCreditUseCase simulerCredit) {
        return new SoumettreDemandeService(demandeRepository, publierEvenement, simulerCredit);
    }

    @Bean
    ConsulterDemandeUseCase consulterDemandeUseCase(DemandeRepository demandeRepository) {
        return new ConsulterDemandeService(demandeRepository);
    }
}
