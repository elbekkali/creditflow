package fr.creditflow.demande.infrastructure.out.postgres;

import static org.assertj.core.api.Assertions.assertThat;

import fr.creditflow.demande.ConteneursDeTest;
import fr.creditflow.demande.application.port.out.DemandeRepository;
import fr.creditflow.demande.application.port.out.PageDemandes;
import fr.creditflow.demande.application.port.out.RechercherDemandes;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.SituationFinanciere;
import fr.creditflow.demande.domain.StatutDemande;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(ConteneursDeTest.class)
class RechercherDemandesPostgresTest {

    @Autowired
    private DemandeRepository repository;

    @Autowired
    private RechercherDemandes rechercherDemandes;

    @Test
    void filtreTrieEtPagine() {
        Demande premiere = enregistrerDemandeAEtudier();
        Demande deuxieme = enregistrerDemandeAEtudier();
        Demande troisieme = enregistrerDemandeAEtudier();

        PageDemandes page0 = rechercherDemandes.rechercher(StatutDemande.A_ETUDIER, 0, 2);
        PageDemandes page1 = rechercherDemandes.rechercher(StatutDemande.A_ETUDIER, 1, 2);
        PageDemandes toutes = rechercherDemandes.rechercher(null, 0, 2);

        assertThat(page0.demandes()).containsExactly(premiere, deuxieme);
        assertThat(page0.total()).isEqualTo(3);
        assertThat(page1.demandes()).containsExactly(troisieme);
        assertThat(toutes.total()).isGreaterThanOrEqualTo(3);
    }

    private Demande enregistrerDemandeAEtudier() {
        Demande demande = Demande.creer(new BigDecimal("15000"), 60,
                new SituationFinanciere(new BigDecimal("3000"), new BigDecimal("1200")));
        demande.soumettre();
        demande.mettreAEtude();
        repository.enregistrer(demande);
        return demande;
    }
}
