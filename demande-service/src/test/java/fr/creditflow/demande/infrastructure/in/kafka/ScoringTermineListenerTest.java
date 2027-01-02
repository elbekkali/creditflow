package fr.creditflow.demande.infrastructure.in.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import fr.creditflow.demande.ConteneursDeTest;
import fr.creditflow.demande.application.port.out.DemandeRepository;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.SituationFinanciere;
import fr.creditflow.demande.domain.StatutDemande;
import java.math.BigDecimal;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaTemplate;

@SpringBootTest
@Import(ConteneursDeTest.class)
class ScoringTermineListenerTest {

    @Autowired
    private DemandeRepository repository;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Test
    void accepteLaDemandeApresUnAvisFavorable() {
        Demande demande = Demande.creer(new BigDecimal("10000"), 48,
                new SituationFinanciere(new BigDecimal("2500"), new BigDecimal("600")));
        demande.soumettre();
        repository.enregistrer(demande);

        kafkaTemplate.send("scoring-termine", demande.id().toString(), """
                {"idEvenement": "7a1d5a5e-3c0e-4b7e-9a55-0d1f5c1b2a33",
                 "idDemande": "%s", "avis": "FAVORABLE", "motif": "Taux acceptable"}
                """.formatted(demande.id()));

        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertThat(repository.trouverParId(demande.id()).orElseThrow().statut())
                        .isEqualTo(StatutDemande.ACCEPTEE));
    }
}
