package fr.creditflow.contrat.infrastructure.out.outbox;

import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Chaque seconde, envoie à Kafka les messages en attente dans la table outbox. */
@Component
public class RelaisOutbox {

    private static final Logger LOG = LoggerFactory.getLogger(RelaisOutbox.class);

    private final MessageOutboxRepository messages;
    private final KafkaTemplate<String, String> kafkaTemplate;

    RelaisOutbox(MessageOutboxRepository messages, KafkaTemplate<String, String> kafkaTemplate) {
        this.messages = messages;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void envoyerLesMessages() {
        for (MessageOutbox message : messages.findTop100ByEnvoyeLeIsNullOrderById()) {
            if (!envoyer(message)) {
                return;
            }
            message.marquerEnvoye();
        }
    }

    /** Retourne vrai seulement si Kafka a confirmé la réception. */
    private boolean envoyer(MessageOutbox message) {
        try {
            kafkaTemplate.send(message.topic(), message.cle(), message.contenu())
                    .get(10, TimeUnit.SECONDS);
            return true;
        } catch (InterruptedException erreur) {
            Thread.currentThread().interrupt();
            return false;
        } catch (Exception erreur) {
            LOG.warn("Kafka ne répond pas, le message reste dans l'outbox : {}", erreur.toString());
            return false;
        }
    }
}
