package fr.creditflow.scoring.infrastructure.out.mongo;

import static org.assertj.core.api.Assertions.assertThat;

import fr.creditflow.scoring.ConteneursDeTest;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(ConteneursDeTest.class)
class EvenementsTraitesMongoTest {

    @Autowired
    private EvenementsTraites evenementsTraites;

    @Test
    void reconnaitUnEvenementMemorise() {
        UUID idEvenement = UUID.randomUUID();
        assertThat(evenementsTraites.dejaTraite(idEvenement)).isFalse();

        evenementsTraites.memoriser(idEvenement);

        assertThat(evenementsTraites.dejaTraite(idEvenement)).isTrue();
    }
}
