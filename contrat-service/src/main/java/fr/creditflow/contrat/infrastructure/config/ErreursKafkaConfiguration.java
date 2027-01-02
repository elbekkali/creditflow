package fr.creditflow.contrat.infrastructure.config;

import java.nio.charset.StandardCharsets;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.header.internals.RecordHeaders;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;
import tools.jackson.core.JacksonException;

/** Après 3 essais, un message en erreur est isolé dans un topic DLT (dead letter topic). */
@Configuration
public class ErreursKafkaConfiguration {

    private static final Logger LOG = LoggerFactory.getLogger(ErreursKafkaConfiguration.class);
    private static final String SUFFIXE = "-dlt";
    private static final long ATTENTE_EN_MS = 1000;
    /** Le premier essai, plus 2 nouveaux : 3 essais au total. */
    private static final long NOUVEAUX_ESSAIS = 2;

    @Bean
    NewTopic topicErreurs() {
        return TopicBuilder.name(KafkaConfiguration.TOPIC_DEMANDE_ACCEPTEE + SUFFIXE).partitions(1).replicas(1).build();
    }

    @Bean
    CommonErrorHandler gestionnaireErreurs(KafkaTemplate<String, String> kafkaTemplate) {
        var isoler = new DeadLetterPublishingRecoverer(kafkaTemplate, (message, erreur) -> {
            TopicPartition destination = topicErreur(message);
            LOG.error("Message isolé dans {} : {}", destination.topic(), cause(erreur));
            return destination;
        });
        isoler.setHeadersFunction((message, erreur) -> new RecordHeaders()
                .add("cause", cause(erreur).getBytes(StandardCharsets.UTF_8)));

        var gestionnaire = new DefaultErrorHandler(
                isoler, new FixedBackOff(ATTENTE_EN_MS, NOUVEAUX_ESSAIS));
        // Un JSON illisible le restera : inutile de réessayer
        gestionnaire.addNotRetryableExceptions(JacksonException.class);
        return gestionnaire;
    }

    private static TopicPartition topicErreur(ConsumerRecord<?, ?> message) {
        return new TopicPartition(message.topic() + SUFFIXE, -1);
    }

    private static String cause(Exception erreur) {
        Throwable origine = NestedExceptionUtils.getMostSpecificCause(erreur);
        return origine.getClass().getSimpleName() + " : " + origine.getMessage();
    }
}
