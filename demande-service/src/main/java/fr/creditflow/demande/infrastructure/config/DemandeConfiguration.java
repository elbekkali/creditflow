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
import org.springframework.transaction.support.TransactionOperations;

@Configuration
public class DemandeConfiguration {

    @Bean
    AppliquerScoringUseCase appliquerScoringUseCase(
            DemandeRepository demandeRepository,
            PublierDecision publierDecision,
            SimulerCreditUseCase simulerCredit,
            TransactionOperations transactions) {
        var service = new AppliquerScoringService(demandeRepository, publierDecision, simulerCredit);
        return (idDemande, avis, motif) -> transactions.executeWithoutResult(
                transaction -> service.appliquer(idDemande, avis, motif));
    }

    @Bean
    SoumettreDemandeUseCase soumettreDemandeUseCase(
            DemandeRepository demandeRepository,
            PublierEvenement publierEvenement,
            SimulerCreditUseCase simulerCredit,
            TransactionOperations transactions) {
        var service = new SoumettreDemandeService(demandeRepository, publierEvenement, simulerCredit);
        return commande -> transactions.execute(transaction -> service.soumettre(commande));
    }

    @Bean
    ConsulterDemandeUseCase consulterDemandeUseCase(DemandeRepository demandeRepository) {
        return new ConsulterDemandeService(demandeRepository);
    }
}
