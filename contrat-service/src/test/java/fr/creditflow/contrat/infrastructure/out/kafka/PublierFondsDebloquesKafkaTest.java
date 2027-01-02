package fr.creditflow.contrat.infrastructure.out.kafka;

import static org.assertj.core.api.Assertions.assertThat;

import fr.creditflow.contrat.ConteneursDeTest;
import fr.creditflow.contrat.application.port.out.PublierFondsDebloques;
import fr.creditflow.contrat.domain.FondsDebloques;
import java.math.BigDecimal;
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
class PublierFondsDebloquesKafkaTest {

    @Autowired
    private PublierFondsDebloques publierFondsDebloques;

    @Autowired
    private KafkaContainer kafka;

    @Test
    void envoieLEvenementDansSonTopic() {
        UUID idDemande = UUID.randomUUID();

        publierFondsDebloques.publier(new FondsDebloques(UUID.randomUUID(), Instant.now(),
                idDemande, UUID.randomUUID(), new BigDecimal("10000")));

        Map<String, Object> proprietes = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG, "test-fonds-debloques",
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        try (var consumer = new KafkaConsumer<String, String>(proprietes)) {
            consumer.subscribe(List.of("fonds-debloques"));
            var messages = consumer.poll(Duration.ofSeconds(20));

            assertThat(messages).hasSize(1);
            assertThat(messages.iterator().next().key()).isEqualTo(idDemande.toString());
            assertThat(messages.iterator().next().value()).contains("10000");
        }
    }
}
