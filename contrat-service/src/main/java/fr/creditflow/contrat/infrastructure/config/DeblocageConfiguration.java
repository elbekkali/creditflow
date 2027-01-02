package fr.creditflow.contrat.infrastructure.config;

import fr.creditflow.contrat.application.port.in.DebloquerFondsUseCase;
import fr.creditflow.contrat.application.port.out.ContratRepository;
import fr.creditflow.contrat.application.port.out.Horloge;
import fr.creditflow.contrat.application.port.out.PublierFondsDebloques;
import fr.creditflow.contrat.application.port.out.TrouverContratsSignes;
import fr.creditflow.contrat.application.service.DebloquerFondsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.support.TransactionOperations;

@Configuration
@EnableScheduling
public class DeblocageConfiguration {

    @Bean
    DebloquerFondsUseCase debloquerFondsUseCase(
            TrouverContratsSignes trouverContratsSignes,
            ContratRepository contratRepository,
            PublierFondsDebloques publierFondsDebloques,
            Horloge horloge,
            TransactionOperations transactions) {
        var service = new DebloquerFondsService(
                trouverContratsSignes, contratRepository, publierFondsDebloques, horloge);
        return () -> transactions.execute(transaction -> service.debloquer());
    }
}
