package fr.creditflow.demande.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.creditflow.demande.application.port.in.SoumettreDemandeCommande;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.StatutDemande;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SoumettreDemandeServiceTest {

    private final DemandeRepositoryEnMemoire repository = new DemandeRepositoryEnMemoire();
    private final SoumettreDemandeService service = new SoumettreDemandeService(repository);

    @Test
    void enregistreUneDemandeSoumise() {
        UUID id = service.soumettre(new SoumettreDemandeCommande(
                new BigDecimal("10000"), 48, new BigDecimal("2500"), new BigDecimal("600")));

        Demande demande = repository.trouverParId(id).orElseThrow();
        assertThat(demande.statut()).isEqualTo(StatutDemande.SOUMISE);
        assertThat(demande.montant()).isEqualByComparingTo("10000");
    }

    @Test
    void nEnregistrePasUneDemandeInvalide() {
        assertThatThrownBy(() -> service.soumettre(new SoumettreDemandeCommande(
                BigDecimal.ZERO, 48, new BigDecimal("2500"), new BigDecimal("600"))))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(repository.nombre()).isZero();
    }
}
