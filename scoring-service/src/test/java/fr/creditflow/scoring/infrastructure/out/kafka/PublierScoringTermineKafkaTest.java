package fr.creditflow.scoring.infrastructure.out.kafka;

import static org.assertj.core.api.Assertions.assertThat;

import fr.creditflow.scoring.ConteneursDeTest;
import fr.creditflow.scoring.application.port.out.PublierScoringTermine;
import fr.creditflow.scoring.domain.Avis;
import fr.creditflow.scoring.domain.ScoringTermine;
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
class PublierScoringTermineKafkaTest {

    @Autowired
    private PublierScoringTermine publierScoringTermine;

    @Autowired
    private KafkaContainer kafka;

    @Test
    void envoieLAvisDansLeTopic() {
        UUID idDemande = UUID.randomUUID();

        publierScoringTermine.publier(new ScoringTermine(
                UUID.randomUUID(), Instant.now(), idDemande, Avis.A_ETUDIER, "Taux intermédiaire"));

        Map<String, Object> proprietes = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG, "test",
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        try (var consumer = new KafkaConsumer<String, String>(proprietes)) {
            consumer.subscribe(List.of("scoring-termine"));
            var messages = consumer.poll(Duration.ofSeconds(20));

            assertThat(messages).hasSize(1);
            assertThat(messages.iterator().next().value())
                    .contains(idDemande.toString(), "A_ETUDIER");
        }
    }
}
