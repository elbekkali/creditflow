package fr.creditflow.scoring.infrastructure.out.ficp;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class FicpSimuleTest {

    private final FicpSimule ficp = new FicpSimule();

    @Test
    void trouveUneDemandeFichee() {
        assertThat(ficp.estFiche(new UUID(0, 0))).isTrue();
    }

    @Test
    void neTrouveRienPourUneAutreDemande() {
        assertThat(ficp.estFiche(new UUID(0, 1))).isFalse();
    }
}
