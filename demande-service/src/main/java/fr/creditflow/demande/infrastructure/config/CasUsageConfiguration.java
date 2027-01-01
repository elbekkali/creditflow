package fr.creditflow.demande.infrastructure.config;

import fr.creditflow.demande.application.port.in.SimulerCreditUseCase;
import fr.creditflow.demande.application.service.SimulerCreditService;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CasUsageConfiguration {

    @Bean
    SimulerCreditUseCase simulerCreditUseCase(
            @Value("${creditflow.taux-annuel}") BigDecimal tauxAnnuel) {
        return new SimulerCreditService(tauxAnnuel);
    }
}
