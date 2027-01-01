package fr.creditflow.scoring.infrastructure.config;

import fr.creditflow.scoring.application.port.in.EvaluerDemandeUseCase;
import fr.creditflow.scoring.application.port.out.ConsulterFicp;
import fr.creditflow.scoring.application.port.out.DossierScoringRepository;
import fr.creditflow.scoring.application.port.out.PublierScoringTermine;
import fr.creditflow.scoring.application.service.EvaluerDemandeService;
import fr.creditflow.scoring.domain.ReglesOctroi;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ScoringConfiguration {

    @Bean
    ReglesOctroi reglesOctroi(
            @Value("${creditflow.scoring.seuil-endettement}") BigDecimal seuil,
            @Value("${creditflow.scoring.plafond-endettement}") BigDecimal plafond) {
        return new ReglesOctroi(seuil, plafond);
    }

    @Bean
    EvaluerDemandeUseCase evaluerDemandeUseCase(
            ConsulterFicp consulterFicp,
            ReglesOctroi reglesOctroi,
            DossierScoringRepository dossierRepository,
            PublierScoringTermine publierScoringTermine) {
        return new EvaluerDemandeService(
                consulterFicp, reglesOctroi, dossierRepository, publierScoringTermine);
    }
}
