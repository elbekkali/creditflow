package fr.creditflow.demande.infrastructure.out.outbox;

import static fr.creditflow.demande.infrastructure.config.KafkaConfiguration.TOPIC_DEMANDE_ACCEPTEE;
import static fr.creditflow.demande.infrastructure.config.KafkaConfiguration.TOPIC_DEMANDE_REFUSEE;

import fr.creditflow.demande.application.port.out.PublierDecision;
import fr.creditflow.demande.domain.DemandeAcceptee;
import fr.creditflow.demande.domain.DemandeRefusee;
import fr.creditflow.demande.domain.EvenementDecision;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class PublierDecisionOutbox implements PublierDecision {

    private final MessageOutboxRepository messages;
    private final JsonMapper jsonMapper;

    PublierDecisionOutbox(MessageOutboxRepository messages, JsonMapper jsonMapper) {
        this.messages = messages;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void publier(EvenementDecision evenement) {
        String topic = switch (evenement) {
            case DemandeAcceptee acceptee -> TOPIC_DEMANDE_ACCEPTEE;
            case DemandeRefusee refusee -> TOPIC_DEMANDE_REFUSEE;
        };
        String payload = jsonMapper.writeValueAsString(evenement);
        messages.save(new MessageOutbox(topic, evenement.idDemande().toString(), payload));
    }
}
