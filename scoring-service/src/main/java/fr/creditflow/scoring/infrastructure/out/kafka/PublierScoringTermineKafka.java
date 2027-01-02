package fr.creditflow.scoring.infrastructure.out.kafka;

import static fr.creditflow.scoring.infrastructure.config.KafkaConfiguration.TOPIC_SCORING_TERMINE;

import fr.creditflow.scoring.application.port.out.PublierScoringTermine;
import fr.creditflow.scoring.domain.ScoringTermine;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class PublierScoringTermineKafka implements PublierScoringTermine {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;

    public PublierScoringTermineKafka(KafkaTemplate<String, String> kafkaTemplate, JsonMapper jsonMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void publier(ScoringTermine evenement) {
        String json = jsonMapper.writeValueAsString(evenement);
        // On attend la réponse de Kafka : en cas d'échec, le message reçu sera relu
        kafkaTemplate.send(TOPIC_SCORING_TERMINE, evenement.idDemande().toString(), json)
                .join();
    }
}
