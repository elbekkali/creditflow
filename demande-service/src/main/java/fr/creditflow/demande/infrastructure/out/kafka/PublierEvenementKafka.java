package fr.creditflow.demande.infrastructure.out.kafka;

import static fr.creditflow.demande.infrastructure.config.KafkaConfiguration.TOPIC_DEMANDE_SOUMISE;

import fr.creditflow.demande.application.port.out.PublierEvenement;
import fr.creditflow.demande.domain.DemandeSoumise;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class PublierEvenementKafka implements PublierEvenement {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;

    public PublierEvenementKafka(KafkaTemplate<String, String> kafkaTemplate, JsonMapper jsonMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void publier(DemandeSoumise evenement) {
        String json = jsonMapper.writeValueAsString(evenement);
        kafkaTemplate.send(TOPIC_DEMANDE_SOUMISE, evenement.idDemande().toString(), json);
    }
}
