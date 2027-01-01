package fr.creditflow.demande.infrastructure.out.postgres;

import static org.assertj.core.api.Assertions.assertThat;

import fr.creditflow.demande.ConteneursDeTest;
import fr.creditflow.demande.application.port.out.DemandeRepository;
import fr.creditflow.demande.domain.DecisionConseiller;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.SituationFinanciere;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(ConteneursDeTest.class)
class MotifDecisionPostgresTest {

    @Autowired
    private DemandeRepository repository;

    @Test
    void conserveLeMotifDuRefus() {
        Demande demande = Demande.creer(new BigDecimal("15000"), 60,
                new SituationFinanciere(new BigDecimal("3000"), new BigDecimal("1200")));
        demande.soumettre();
        demande.mettreAEtude();
        demande.decider(DecisionConseiller.REFUSER, "Revenus trop irréguliers");
        repository.enregistrer(demande);

        Demande relue = repository.trouverParId(demande.id()).orElseThrow();

        assertThat(relue.motifDecision()).isEqualTo("Revenus trop irréguliers");
    }
}
