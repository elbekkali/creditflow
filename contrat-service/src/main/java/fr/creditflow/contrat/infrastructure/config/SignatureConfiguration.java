package fr.creditflow.contrat.infrastructure.config;

import fr.creditflow.contrat.application.port.in.DemanderCodeSignatureUseCase;
import fr.creditflow.contrat.application.port.in.SeRetracterUseCase;
import fr.creditflow.contrat.application.port.in.SignerContratUseCase;
import fr.creditflow.contrat.application.port.out.ContratRepository;
import fr.creditflow.contrat.application.port.out.EnvoyerCode;
import fr.creditflow.contrat.application.port.out.GenererCode;
import fr.creditflow.contrat.application.port.out.Horloge;
import fr.creditflow.contrat.application.service.DemanderCodeSignatureService;
import fr.creditflow.contrat.application.service.SeRetracterService;
import fr.creditflow.contrat.application.service.SignerContratService;
import java.security.SecureRandom;
import java.time.Instant;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SignatureConfiguration {

    @Bean
    Horloge horloge() {
        return Instant::now;
    }

    @Bean
    GenererCode genererCode() {
        SecureRandom hasard = new SecureRandom();
        return () -> String.valueOf(hasard.nextInt(100_000, 1_000_000));
    }

    @Bean
    DemanderCodeSignatureUseCase demanderCodeSignatureUseCase(
            ContratRepository contratRepository, GenererCode genererCode, EnvoyerCode envoyerCode) {
        return new DemanderCodeSignatureService(contratRepository, genererCode, envoyerCode);
    }

    @Bean
    SeRetracterUseCase seRetracterUseCase(ContratRepository contratRepository, Horloge horloge) {
        return new SeRetracterService(contratRepository, horloge);
    }

    @Bean
    SignerContratUseCase signerContratUseCase(ContratRepository contratRepository, Horloge horloge) {
        return new SignerContratService(contratRepository, horloge);
    }
}
