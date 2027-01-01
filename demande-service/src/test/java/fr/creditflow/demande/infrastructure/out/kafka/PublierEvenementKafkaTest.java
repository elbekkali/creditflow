package fr.creditflow.demande.infrastructure.out.kafka;

import static org.assertj.core.api.Assertions.assertThat;

import fr.creditflow.demande.ConteneursDeTest;
import fr.creditflow.demande.application.port.out.PublierEvenement;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.DemandeSoumise;
import fr.creditflow.demande.domain.SituationFinanciere;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.testcontainers.kafka.KafkaContainer;

@SpringBootTest
@Import(ConteneursDeTest.class)
class PublierEvenementKafkaTest {

    @Autowired
    private PublierEvenement publierEvenement;

    @Autowired
    private KafkaContainer kafka;

    @Test
    void envoieLEvenementEnJsonDansLeTopic() {
        Demande demande = Demande.creer(new BigDecimal("10000"), 48,
                new SituationFinanciere(new BigDecimal("2500"), new BigDecimal("600")));
        DemandeSoumise evenement = DemandeSoumise.depuis(demande, new BigDecimal("230.29"));

        publierEvenement.publier(evenement);

        try (KafkaConsumer<String, String> consumer = consumer()) {
            consumer.subscribe(List.of("demande-soumise"));
            ConsumerRecords<String, String> messages = consumer.poll(Duration.ofSeconds(20));

            assertThat(messages).hasSize(1);
            var message = messages.iterator().next();
            assertThat(message.key()).isEqualTo(demande.id().toString());
            assertThat(message.value()).contains(evenement.idEvenement().toString());
        }
    }

    private KafkaConsumer<String, String> consumer() {
        return new KafkaConsumer<>(Map.<String, Object>of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG, "test",
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class));
    }
}
