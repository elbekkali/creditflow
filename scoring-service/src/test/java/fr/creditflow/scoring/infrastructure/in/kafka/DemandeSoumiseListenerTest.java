package fr.creditflow.scoring.infrastructure.in.kafka;

import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import fr.creditflow.scoring.ConteneursDeTest;
import fr.creditflow.scoring.application.port.in.DemandeAEvaluer;
import fr.creditflow.scoring.application.port.in.EvaluerDemandeUseCase;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
@Import(ConteneursDeTest.class)
class DemandeSoumiseListenerTest {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @MockitoBean
    private EvaluerDemandeUseCase evaluerDemande;

    @Test
    void evalueLaDemandeRecueDepuisKafka() {
        UUID id = UUID.fromString("6f53fa52-dfb7-4c90-8a6b-d247eae3f16f");
        String json = """
                {"idEvenement": "0228f9b9-8c96-4771-b056-a91ed1389d9a",
                 "date": "2027-01-01T19:10:16Z",
                 "idDemande": "6f53fa52-dfb7-4c90-8a6b-d247eae3f16f",
                 "montant": 15000, "dureeEnMois": 60,
                 "revenusMensuels": 3000, "chargesMensuelles": 700,
                 "mensualite": 283.07}
                """;

        kafkaTemplate.send("demande-soumise", id.toString(), json);

        verify(evaluerDemande, timeout(20_000).atLeastOnce()).evaluer(new DemandeAEvaluer(
                id, new BigDecimal("3000"), new BigDecimal("700"), new BigDecimal("283.07")));
    }
}
