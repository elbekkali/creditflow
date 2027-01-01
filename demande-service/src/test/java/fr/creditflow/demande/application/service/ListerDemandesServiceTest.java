package fr.creditflow.demande.application.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.creditflow.demande.application.port.out.PageDemandes;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ListerDemandesServiceTest {

    private final ListerDemandesService service = new ListerDemandesService(
            (statut, page, taille) -> new PageDemandes(List.of(), page, taille, 0));

    @ParameterizedTest(name = "page {0}, taille {1}")
    @CsvSource({"-1, 20", "0, 0", "0, 101"})
    void refuseUnePaginationInvalide(int page, int taille) {
        assertThatThrownBy(() -> service.lister(null, page, taille))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
