package fr.creditflow.contrat.infrastructure.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfiguration {

    public static final String TOPIC_DEMANDE_ACCEPTEE = "demande-acceptee";
    public static final String TOPIC_FONDS_DEBLOQUES = "fonds-debloques";

    @Bean
    NewTopic topicDemandeAcceptee() {
        return TopicBuilder.name(TOPIC_DEMANDE_ACCEPTEE).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic topicFondsDebloques() {
        return TopicBuilder.name(TOPIC_FONDS_DEBLOQUES).partitions(3).replicas(1).build();
    }
}
