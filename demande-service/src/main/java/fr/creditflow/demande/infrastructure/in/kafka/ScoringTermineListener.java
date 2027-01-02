package fr.creditflow.demande.infrastructure.in.kafka;

import static fr.creditflow.demande.infrastructure.config.KafkaConfiguration.TOPIC_SCORING_TERMINE;

import fr.creditflow.demande.application.port.in.AppliquerScoringUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ScoringTermineListener {

    private static final Logger LOG = LoggerFactory.getLogger(ScoringTermineListener.class);

    private final AppliquerScoringUseCase appliquerScoring;
    private final JsonMapper jsonMapper;

    public ScoringTermineListener(AppliquerScoringUseCase appliquerScoring, JsonMapper jsonMapper) {
        this.appliquerScoring = appliquerScoring;
        this.jsonMapper = jsonMapper;
    }

    @KafkaListener(topics = TOPIC_SCORING_TERMINE)
    public void recevoir(String json) {
        ScoringTermineMessage message = jsonMapper.readValue(json, ScoringTermineMessage.class);
        appliquerScoring.appliquer(message.idDemande(), message.avis(), message.motif());
        LOG.info("Avis {} reçu pour la demande {}", message.avis(), message.idDemande());
    }
}
