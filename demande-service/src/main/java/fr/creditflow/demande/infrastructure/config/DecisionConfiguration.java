package fr.creditflow.demande.infrastructure.config;

import fr.creditflow.demande.application.port.in.DeciderDemandeUseCase;
import fr.creditflow.demande.application.port.in.SimulerCreditUseCase;
import fr.creditflow.demande.application.port.out.DemandeRepository;
import fr.creditflow.demande.application.port.out.PublierDecision;
import fr.creditflow.demande.application.service.DeciderDemandeService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.support.TransactionOperations;

@Configuration
public class DecisionConfiguration {

    @Bean
    DeciderDemandeUseCase deciderDemandeUseCase(
            DemandeRepository demandeRepository,
            PublierDecision publierDecision,
            SimulerCreditUseCase simulerCredit,
            TransactionOperations transactions) {
        var service = new DeciderDemandeService(demandeRepository, publierDecision, simulerCredit);
        return (idDemande, decision, motif) -> transactions.executeWithoutResult(
                transaction -> service.decider(idDemande, decision, motif));
    }
}
