package fr.creditflow.contrat.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ContratTest {

    private static final UUID ID_DEMANDE = UUID.randomUUID();

    @Test
    void unNouveauContratEstASigner() {
        Contrat contrat = contrat("10000", 48);

        assertThat(contrat.id()).isNotNull();
        assertThat(contrat.idDemande()).isEqualTo(ID_DEMANDE);
        assertThat(contrat.montant()).isEqualByComparingTo("10000");
        assertThat(contrat.dureeEnMois()).isEqualTo(48);
        assertThat(contrat.tauxAnnuel()).isEqualByComparingTo("5");
        assertThat(contrat.mensualite()).isEqualByComparingTo("230.29");
        assertThat(contrat.statut()).isEqualTo(StatutContrat.A_SIGNER);
    }

    @Test
    void refuseUnMontantNul() {
        assertThatThrownBy(() -> contrat("0", 48))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("montant");
    }

    @Test
    void refuseUneDureeNulle() {
        assertThatThrownBy(() -> contrat("10000", 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("durée");
    }

    private Contrat contrat(String montant, int dureeEnMois) {
        return Contrat.creer(ID_DEMANDE, new BigDecimal(montant), dureeEnMois,
                new BigDecimal("5"), new BigDecimal("230.29"));
    }
}
