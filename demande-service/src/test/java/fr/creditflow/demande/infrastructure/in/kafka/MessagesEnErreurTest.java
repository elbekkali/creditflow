package fr.creditflow.demande.infrastructure.in.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import fr.creditflow.demande.ConteneursDeTest;
import fr.creditflow.demande.application.port.in.AppliquerScoringUseCase;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.kafka.KafkaContainer;

@SpringBootTest
@Import(ConteneursDeTest.class)
class MessagesEnErreurTest {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private KafkaContainer kafka;

    @MockitoBean
    private AppliquerScoringUseCase appliquerScoring;

    @Test
    void essaieTroisFoisPuisIsoleLeMessageAvecSaCause() {
        UUID idDemande = UUID.randomUUID();
        doThrow(new IllegalStateException("Base indisponible"))
                .when(appliquerScoring).appliquer(eq(idDemande), any(), any());

        kafkaTemplate.send("scoring-termine", idDemande.toString(), avisFavorable(idDemande));

        var message = LecteurDeTopic.attendre(kafka, "scoring-termine-dlt", idDemande.toString());
        String cause = new String(
                message.headers().lastHeader("cause").value(), StandardCharsets.UTF_8);
        assertThat(cause).isEqualTo("IllegalStateException : Base indisponible");
        verify(appliquerScoring, times(3)).appliquer(eq(idDemande), any(), any());
    }

    @Test
    void unMessageIllisibleNeBloquePasLeSuivant() {
        UUID idDemande = UUID.randomUUID();

        kafkaTemplate.send("scoring-termine", "meme-cle", "ceci n'est pas du JSON");
        kafkaTemplate.send("scoring-termine", "meme-cle", avisFavorable(idDemande));

        verify(appliquerScoring, timeout(20_000)).appliquer(eq(idDemande), any(), any());
        LecteurDeTopic.attendre(kafka, "scoring-termine-dlt", "ceci n'est pas du JSON");
    }

    private String avisFavorable(UUID idDemande) {
        return """
                {"idEvenement": "%s", "idDemande": "%s",
                 "avis": "FAVORABLE", "motif": "Taux acceptable"}
                """.formatted(UUID.randomUUID(), idDemande);
    }
}
