package fr.creditflow.demande.infrastructure.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfiguration {

    public static final String TOPIC_DEMANDE_SOUMISE = "demande-soumise";
    public static final String TOPIC_SCORING_TERMINE = "scoring-termine";
    public static final String TOPIC_DEMANDE_ACCEPTEE = "demande-acceptee";
    public static final String TOPIC_DEMANDE_REFUSEE = "demande-refusee";

    @Bean
    NewTopic topicDemandeSoumise() {
        return topic(TOPIC_DEMANDE_SOUMISE);
    }

    @Bean
    NewTopic topicScoringTermine() {
        return topic(TOPIC_SCORING_TERMINE);
    }

    @Bean
    NewTopic topicDemandeAcceptee() {
        return topic(TOPIC_DEMANDE_ACCEPTEE);
    }

    @Bean
    NewTopic topicDemandeRefusee() {
        return topic(TOPIC_DEMANDE_REFUSEE);
    }

    private static NewTopic topic(String nom) {
        return TopicBuilder.name(nom).partitions(3).replicas(1).build();
    }
}
