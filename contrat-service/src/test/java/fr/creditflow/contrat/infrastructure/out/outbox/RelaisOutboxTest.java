package fr.creditflow.contrat.infrastructure.out.outbox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeoutException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

class RelaisOutboxTest {

    private final MessageOutboxRepository messages = mock();
    private final KafkaTemplate<String, String> kafkaTemplate = mock();
    private final RelaisOutbox relais = new RelaisOutbox(messages, kafkaTemplate);
    private final MessageOutbox premier = new MessageOutbox("topic", "cle-1", "premier");
    private final MessageOutbox second = new MessageOutbox("topic", "cle-2", "second");

    @BeforeEach
    void deuxMessagesEnAttente() {
        when(messages.findTop100ByEnvoyeLeIsNullOrderById()).thenReturn(List.of(premier, second));
    }

    @Test
    void marqueLesMessagesConfirmesParKafka() {
        when(kafkaTemplate.send("topic", "cle-1", "premier"))
                .thenReturn(CompletableFuture.completedFuture(null));
        when(kafkaTemplate.send("topic", "cle-2", "second"))
                .thenReturn(CompletableFuture.completedFuture(null));

        relais.envoyerLesMessages();

        assertThat(premier.estEnvoye()).isTrue();
        assertThat(second.estEnvoye()).isTrue();
    }

    @Test
    void sArreteAuPremierEchecPourGarderLOrdre() {
        when(kafkaTemplate.send("topic", "cle-1", "premier"))
                .thenReturn(CompletableFuture.failedFuture(new TimeoutException("Kafka est arrêté")));

        relais.envoyerLesMessages();

        assertThat(premier.estEnvoye()).isFalse();
        assertThat(second.estEnvoye()).isFalse();
        verify(kafkaTemplate, never()).send("topic", "cle-2", "second");
    }
}
