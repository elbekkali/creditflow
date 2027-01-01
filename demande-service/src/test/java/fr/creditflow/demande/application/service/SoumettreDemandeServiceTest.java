package fr.creditflow.demande.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.creditflow.demande.application.port.in.SoumettreDemandeCommande;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.DemandeSoumise;
import fr.creditflow.demande.domain.StatutDemande;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SoumettreDemandeServiceTest {

    private final DemandeRepositoryEnMemoire repository = new DemandeRepositoryEnMemoire();
    private final List<DemandeSoumise> evenements = new ArrayList<>();
    private final SoumettreDemandeService service =
            new SoumettreDemandeService(repository, evenements::add,
                    new SimulerCreditService(new BigDecimal("5")));

    @Test
    void enregistreUneDemandeSoumise() {
        UUID id = service.soumettre(commande("10000"));

        Demande demande = repository.trouverParId(id).orElseThrow();
        assertThat(demande.statut()).isEqualTo(StatutDemande.SOUMISE);
        assertThat(demande.montant()).isEqualByComparingTo("10000");
    }

    @Test
    void publieUnEvenementPourLaDemande() {
        UUID id = service.soumettre(commande("10000"));

        assertThat(evenements).hasSize(1);
        assertThat(evenements.getFirst().idDemande()).isEqualTo(id);
        assertThat(evenements.getFirst().idEvenement()).isNotNull();
        assertThat(evenements.getFirst().mensualite()).isEqualByComparingTo("230.29");
    }

    @Test
    void neFaitRienSiLaDemandeEstInvalide() {
        assertThatThrownBy(() -> service.soumettre(commande("0")))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(repository.nombre()).isZero();
        assertThat(evenements).isEmpty();
    }

    private SoumettreDemandeCommande commande(String montant) {
        return new SoumettreDemandeCommande(
                new BigDecimal(montant), 48, new BigDecimal("2500"), new BigDecimal("600"));
    }
}
