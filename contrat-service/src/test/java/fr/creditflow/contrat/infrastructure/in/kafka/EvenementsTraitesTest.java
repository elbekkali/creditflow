package fr.creditflow.contrat.infrastructure.in.kafka;

import static org.assertj.core.api.Assertions.assertThat;

import fr.creditflow.contrat.ConteneursDeTest;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.support.TransactionOperations;

@SpringBootTest
@Import(ConteneursDeTest.class)
class EvenementsTraitesTest {

    @Autowired
    private EvenementsTraites evenementsTraites;

    @Autowired
    private TransactionOperations transactions;

    @Test
    void reconnaitUnEvenementDejaTraite() {
        UUID idEvenement = UUID.randomUUID();

        assertThat(evenementsTraites.premiereFois(idEvenement)).isTrue();
        assertThat(evenementsTraites.premiereFois(idEvenement)).isFalse();
    }

    @Test
    void oublieLEvenementSiLeTraitementEchoue() {
        UUID idEvenement = UUID.randomUUID();

        transactions.executeWithoutResult(transaction -> {
            evenementsTraites.premiereFois(idEvenement);
            transaction.setRollbackOnly();
        });

        assertThat(evenementsTraites.premiereFois(idEvenement)).isTrue();
    }
}
