package fr.creditflow.demande;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(ConteneursDeTest.class)
class DemandeApplicationTest {

    @Test
    void leContexteSpringDemarre() {
    }
}
