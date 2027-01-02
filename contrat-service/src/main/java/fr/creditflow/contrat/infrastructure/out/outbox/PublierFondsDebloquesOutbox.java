package fr.creditflow.contrat.infrastructure.out.outbox;

import static fr.creditflow.contrat.infrastructure.config.KafkaConfiguration.TOPIC_FONDS_DEBLOQUES;

import fr.creditflow.contrat.application.port.out.PublierFondsDebloques;
import fr.creditflow.contrat.domain.FondsDebloques;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class PublierFondsDebloquesOutbox implements PublierFondsDebloques {

    private final MessageOutboxRepository messages;
    private final JsonMapper jsonMapper;

    PublierFondsDebloquesOutbox(MessageOutboxRepository messages, JsonMapper jsonMapper) {
        this.messages = messages;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void publier(FondsDebloques evenement) {
        String json = jsonMapper.writeValueAsString(evenement);
        messages.save(new MessageOutbox(
                TOPIC_FONDS_DEBLOQUES, evenement.idDemande().toString(), json));
    }
}
