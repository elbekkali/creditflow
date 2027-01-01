package fr.creditflow.demande.infrastructure.out.kafka;

import static fr.creditflow.demande.infrastructure.config.KafkaConfiguration.TOPIC_DEMANDE_ACCEPTEE;
import static fr.creditflow.demande.infrastructure.config.KafkaConfiguration.TOPIC_DEMANDE_REFUSEE;

import fr.creditflow.demande.application.port.out.PublierDecision;
import fr.creditflow.demande.domain.DemandeAcceptee;
import fr.creditflow.demande.domain.DemandeRefusee;
import fr.creditflow.demande.domain.EvenementDecision;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class PublierDecisionKafka implements PublierDecision {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;

    public PublierDecisionKafka(KafkaTemplate<String, String> kafkaTemplate, JsonMapper jsonMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void publier(EvenementDecision evenement) {
        String topic = switch (evenement) {
            case DemandeAcceptee acceptee -> TOPIC_DEMANDE_ACCEPTEE;
            case DemandeRefusee refusee -> TOPIC_DEMANDE_REFUSEE;
        };
        kafkaTemplate.send(topic, evenement.idDemande().toString(),
                jsonMapper.writeValueAsString(evenement));
    }
}
