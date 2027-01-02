package fr.creditflow.contrat.infrastructure.in.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import fr.creditflow.contrat.ConteneursDeTest;
import fr.creditflow.contrat.application.port.out.ContratRepository;
import fr.creditflow.contrat.domain.Contrat;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaTemplate;

@SpringBootTest
@Import(ConteneursDeTest.class)
class DemandeAccepteeListenerTest {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ContratRepository repository;

    @Test
    void creeLeContratALaReceptionDeLEvenement() {
        UUID idDemande = UUID.randomUUID();

        kafkaTemplate.send("demande-acceptee", idDemande.toString(), """
                {"idEvenement": "0228f9b9-8c96-4771-b056-a91ed1389d9a",
                 "date": "2027-01-02T13:00:00Z",
                 "idDemande": "%s",
                 "montant": 15000, "dureeEnMois": 60,
                 "tauxAnnuel": 5.0, "mensualite": 283.07}
                """.formatted(idDemande));

        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertThat(repository.trouverParDemande(idDemande)).isPresent());
        Contrat contrat = repository.trouverParDemande(idDemande).orElseThrow();
        assertThat(contrat.montant()).isEqualByComparingTo("15000");
        assertThat(contrat.mensualite()).isEqualByComparingTo("283.07");
    }
}
