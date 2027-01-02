package fr.creditflow.contrat.infrastructure.out.sms;

import fr.creditflow.contrat.application.port.out.EnvoyerCode;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Simule un SMS. Un vrai service n'écrirait jamais le code dans les logs. */
@Component
public class EnvoyerCodeSimule implements EnvoyerCode {

    private static final Logger LOG = LoggerFactory.getLogger(EnvoyerCodeSimule.class);

    @Override
    public void envoyer(UUID idContrat, String code) {
        LOG.info("[SMS simulé] Code de signature du contrat {} : {}", idContrat, code);
    }
}
