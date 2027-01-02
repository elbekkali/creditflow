package fr.creditflow.contrat.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EcheancierTest {

    @Test
    void contientUneEcheanceParMois() {
        List<Echeance> echeancier = echeancier("10000", 48, "5", "230.29");

        assertThat(echeancier).hasSize(48);
        assertThat(echeancier.getFirst().numero()).isEqualTo(1);
        assertThat(echeancier.getLast().numero()).isEqualTo(48);
    }

    @Test
    void separeLesInteretsEtLeCapital() {
        Echeance premiere = echeancier("10000", 48, "5", "230.29").getFirst();

        assertThat(premiere.interets()).isEqualByComparingTo("41.67");
        assertThat(premiere.capital()).isEqualByComparingTo("188.62");
        assertThat(premiere.restantDu()).isEqualByComparingTo("9811.38");
    }

    @ParameterizedTest(name = "{0} euros sur {1} mois à {2} %")
    @CsvSource({
            "10000, 48, 5, 230.29",
            "15000, 60, 5, 283.07",
            "1200, 12, 0, 100",
            "1000, 3, 0, 333.33"
    })
    void rembourseExactementLeMontantEmprunte(
            String montant, int duree, String taux, String mensualite) {
        List<Echeance> echeancier = echeancier(montant, duree, taux, mensualite);

        BigDecimal capitalTotal = echeancier.stream()
                .map(Echeance::capital)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(capitalTotal).isEqualByComparingTo(montant);
        assertThat(echeancier.getLast().restantDu()).isEqualByComparingTo("0");
    }

    @Test
    void ajusteLaDerniereMensualite() {
        Echeance derniere = echeancier("1000", 3, "0", "333.33").getLast();

        assertThat(derniere.mensualite()).isEqualByComparingTo("333.34");
    }

    private List<Echeance> echeancier(String montant, int duree, String taux, String mensualite) {
        return Contrat.creer(UUID.randomUUID(), new BigDecimal(montant), duree,
                new BigDecimal(taux), new BigDecimal(mensualite)).echeancier();
    }
}
