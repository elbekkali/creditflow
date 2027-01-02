package fr.creditflow.contrat.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import fr.creditflow.contrat.domain.Contrat;
import fr.creditflow.contrat.domain.FondsDebloques;
import fr.creditflow.contrat.domain.StatutContrat;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DebloquerFondsServiceTest {

    private static final Instant MAINTENANT = Instant.parse("2027-01-20T05:00:00Z");

    private final ContratRepositoryEnMemoire repository = new ContratRepositoryEnMemoire();
    private final List<FondsDebloques> evenements = new ArrayList<>();
    private final DebloquerFondsService service = new DebloquerFondsService(
            () -> repository.contrats.stream()
                    .filter(contrat -> contrat.statut() == StatutContrat.SIGNE)
                    .toList(),
            repository, evenements::add, () -> MAINTENANT);

    @Test
    void debloqueSeulementLesContratsEligibles() {
        Contrat ancien = contratSigneLe("2027-01-02T13:00:00Z");
        Contrat recent = contratSigneLe("2027-01-19T13:00:00Z");

        int nombre = service.debloquer();

        assertThat(nombre).isEqualTo(1);
        assertThat(ancien.statut()).isEqualTo(StatutContrat.FONDS_DEBLOQUES);
        assertThat(recent.statut()).isEqualTo(StatutContrat.SIGNE);
        assertThat(evenements).singleElement().satisfies(evenement -> {
            assertThat(evenement.idContrat()).isEqualTo(ancien.id());
            assertThat(evenement.idDemande()).isEqualTo(ancien.idDemande());
            assertThat(evenement.montant()).isEqualByComparingTo("10000");
            assertThat(evenement.date()).isEqualTo(MAINTENANT);
        });
    }

    @Test
    void neDebloquePasDeuxFoisLeMemeContrat() {
        contratSigneLe("2027-01-02T13:00:00Z");

        service.debloquer();
        int secondPassage = service.debloquer();

        assertThat(secondPassage).isZero();
        assertThat(evenements).hasSize(1);
    }

    private Contrat contratSigneLe(String date) {
        Contrat contrat = Contrat.creer(UUID.randomUUID(), new BigDecimal("10000"), 48,
                new BigDecimal("5"), new BigDecimal("230.29"));
        contrat.demanderSignature("123456");
        contrat.signer("123456", Instant.parse(date));
        repository.enregistrer(contrat);
        return contrat;
    }
}
