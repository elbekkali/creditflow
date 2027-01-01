package fr.creditflow.demande.infrastructure.out.postgres;

import static org.assertj.core.api.Assertions.assertThat;

import fr.creditflow.demande.ConteneursDeTest;
import fr.creditflow.demande.application.port.out.DemandeRepository;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.SituationFinanciere;
import fr.creditflow.demande.domain.StatutDemande;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(ConteneursDeTest.class)
class DemandeRepositoryPostgresTest {

    @Autowired
    private DemandeRepository repository;

    @Test
    void relitUneDemandeEnregistree() {
        Demande demande = demandeSoumise();
        repository.enregistrer(demande);

        Demande relue = repository.trouverParId(demande.id()).orElseThrow();

        assertThat(relue).isEqualTo(demande);
        assertThat(relue.statut()).isEqualTo(StatutDemande.SOUMISE);
        assertThat(relue.montant()).isEqualByComparingTo("10000");
        assertThat(relue.dureeEnMois()).isEqualTo(48);
        assertThat(relue.situation().revenusMensuels()).isEqualByComparingTo("2500");
        assertThat(relue.situation().chargesMensuelles()).isEqualByComparingTo("600");
    }

    @Test
    void conserveLeNouveauStatut() {
        Demande demande = demandeSoumise();
        repository.enregistrer(demande);
        demande.accepter();
        repository.enregistrer(demande);

        Demande relue = repository.trouverParId(demande.id()).orElseThrow();

        assertThat(relue.statut()).isEqualTo(StatutDemande.ACCEPTEE);
    }

    @Test
    void neTrouvePasUneDemandeInconnue() {
        assertThat(repository.trouverParId(UUID.randomUUID())).isEmpty();
    }

    private Demande demandeSoumise() {
        Demande demande = Demande.creer(new BigDecimal("10000"), 48,
                new SituationFinanciere(new BigDecimal("2500"), new BigDecimal("600")));
        demande.soumettre();
        return demande;
    }
}
