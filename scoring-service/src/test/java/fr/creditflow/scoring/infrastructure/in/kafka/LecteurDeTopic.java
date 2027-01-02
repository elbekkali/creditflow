package fr.creditflow.scoring.infrastructure.in.kafka;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.testcontainers.kafka.KafkaContainer;

/** Attend, au plus 20 secondes, un message qui contient un texte donné. */
final class LecteurDeTopic {

    private LecteurDeTopic() {
    }

    static ConsumerRecord<String, String> attendre(KafkaContainer kafka, String topic, String texte) {
        Map<String, Object> proprietes = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG, UUID.randomUUID().toString(),
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        Instant limite = Instant.now().plusSeconds(20);
        try (var consumer = new KafkaConsumer<String, String>(proprietes)) {
            consumer.subscribe(List.of(topic));
            while (Instant.now().isBefore(limite)) {
                for (ConsumerRecord<String, String> message : consumer.poll(Duration.ofMillis(500))) {
                    if (message.value().contains(texte)) {
                        return message;
                    }
                }
            }
        }
        throw new AssertionError("Aucun message avec « " + texte + " » dans " + topic);
    }
}
