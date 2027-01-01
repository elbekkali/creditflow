package fr.creditflow.scoring.infrastructure.config;

import fr.creditflow.scoring.application.port.in.EvaluerDemandeUseCase;
import fr.creditflow.scoring.application.port.out.ConsulterFicp;
import fr.creditflow.scoring.application.service.EvaluerDemandeService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ScoringConfiguration {

    @Bean
    EvaluerDemandeUseCase evaluerDemandeUseCase(ConsulterFicp consulterFicp) {
        return new EvaluerDemandeService(consulterFicp);
    }
}
