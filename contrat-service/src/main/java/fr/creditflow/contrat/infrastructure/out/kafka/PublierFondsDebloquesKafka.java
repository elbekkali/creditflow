package fr.creditflow.contrat.infrastructure.out.kafka;

import static fr.creditflow.contrat.infrastructure.config.KafkaConfiguration.TOPIC_FONDS_DEBLOQUES;

import fr.creditflow.contrat.application.port.out.PublierFondsDebloques;
import fr.creditflow.contrat.domain.FondsDebloques;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class PublierFondsDebloquesKafka implements PublierFondsDebloques {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;

    public PublierFondsDebloquesKafka(
            KafkaTemplate<String, String> kafkaTemplate, JsonMapper jsonMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void publier(FondsDebloques evenement) {
        kafkaTemplate.send(TOPIC_FONDS_DEBLOQUES, evenement.idDemande().toString(),
                jsonMapper.writeValueAsString(evenement));
    }
}
