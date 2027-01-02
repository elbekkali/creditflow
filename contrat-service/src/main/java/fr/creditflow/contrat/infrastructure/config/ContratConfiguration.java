package fr.creditflow.contrat.infrastructure.config;

import fr.creditflow.contrat.application.port.in.ConsulterContratUseCase;
import fr.creditflow.contrat.application.port.in.CreerContratUseCase;
import fr.creditflow.contrat.application.port.out.ContratRepository;
import fr.creditflow.contrat.application.service.ConsulterContratService;
import fr.creditflow.contrat.application.service.CreerContratService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ContratConfiguration {

    @Bean
    CreerContratUseCase creerContratUseCase(ContratRepository contratRepository) {
        return new CreerContratService(contratRepository);
    }

    @Bean
    ConsulterContratUseCase consulterContratUseCase(ContratRepository contratRepository) {
        return new ConsulterContratService(contratRepository);
    }
}
