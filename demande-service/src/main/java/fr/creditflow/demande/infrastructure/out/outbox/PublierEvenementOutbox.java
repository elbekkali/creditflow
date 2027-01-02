package fr.creditflow.demande.infrastructure.out.outbox;

import static fr.creditflow.demande.infrastructure.config.KafkaConfiguration.TOPIC_DEMANDE_SOUMISE;

import fr.creditflow.demande.application.port.out.PublierEvenement;
import fr.creditflow.demande.domain.DemandeSoumise;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class PublierEvenementOutbox implements PublierEvenement {

    private final MessageOutboxRepository messages;
    private final JsonMapper jsonMapper;

    PublierEvenementOutbox(MessageOutboxRepository messages, JsonMapper jsonMapper) {
        this.messages = messages;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void publier(DemandeSoumise evenement) {
        String json = jsonMapper.writeValueAsString(evenement);
        messages.save(new MessageOutbox(
                TOPIC_DEMANDE_SOUMISE, evenement.idDemande().toString(), json));
    }
}
