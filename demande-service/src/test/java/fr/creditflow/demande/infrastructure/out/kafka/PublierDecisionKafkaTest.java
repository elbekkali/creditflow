package fr.creditflow.demande.infrastructure.out.kafka;

import static org.assertj.core.api.Assertions.assertThat;

import fr.creditflow.demande.ConteneursDeTest;
import fr.creditflow.demande.application.port.out.PublierDecision;
import fr.creditflow.demande.domain.DemandeRefusee;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.testcontainers.kafka.KafkaContainer;

@SpringBootTest
@Import(ConteneursDeTest.class)
class PublierDecisionKafkaTest {

    @Autowired
    private PublierDecision publierDecision;

    @Autowired
    private KafkaContainer kafka;

    @Test
    void envoieUnRefusDansSonTopic() {
        UUID idDemande = UUID.randomUUID();

        publierDecision.publier(new DemandeRefusee(
                UUID.randomUUID(), Instant.now(), idDemande, "Revenus trop irréguliers"));

        Map<String, Object> proprietes = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG, "test-decision",
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        try (var consumer = new KafkaConsumer<String, String>(proprietes)) {
            consumer.subscribe(List.of("demande-refusee"));
            var messages = consumer.poll(Duration.ofSeconds(20));

            assertThat(messages).hasSize(1);
            assertThat(messages.iterator().next().value())
                    .contains(idDemande.toString(), "Revenus trop irréguliers");
        }
    }
}
