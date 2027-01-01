package fr.creditflow.demande.infrastructure.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfiguration {

    public static final String TOPIC_DEMANDE_SOUMISE = "demande-soumise";
    public static final String TOPIC_SCORING_TERMINE = "scoring-termine";

    @Bean
    NewTopic topicDemandeSoumise() {
        return TopicBuilder.name(TOPIC_DEMANDE_SOUMISE).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic topicScoringTermine() {
        return TopicBuilder.name(TOPIC_SCORING_TERMINE).partitions(3).replicas(1).build();
    }
}
