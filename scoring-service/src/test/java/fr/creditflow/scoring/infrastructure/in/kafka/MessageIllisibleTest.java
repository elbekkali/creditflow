package fr.creditflow.scoring.infrastructure.in.kafka;

import static org.assertj.core.api.Assertions.assertThat;

import fr.creditflow.scoring.ConteneursDeTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaTemplate;
import org.testcontainers.kafka.KafkaContainer;

@SpringBootTest
@Import(ConteneursDeTest.class)
class MessageIllisibleTest {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private KafkaContainer kafka;

    @Test
    void isoleUnMessageIllisibleAvecSaCause() {
        kafkaTemplate.send("demande-soumise", "cle", "ceci n'est pas du JSON");

        var message = LecteurDeTopic.attendre(kafka, "demande-soumise-dlt", "ceci n'est pas du JSON");

        assertThat(message.headers().lastHeader("cause")).isNotNull();
    }
}
