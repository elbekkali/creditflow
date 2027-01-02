package fr.creditflow.scoring.infrastructure.in.kafka;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import fr.creditflow.scoring.application.port.in.EvaluerDemandeUseCase;
import fr.creditflow.scoring.infrastructure.out.mongo.EvenementsTraites;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class DemandeSoumiseDoublonTest {

    private final UUID idEvenement = UUID.randomUUID();
    private final EvaluerDemandeUseCase evaluerDemande = mock();
    private final EvenementsTraites evenementsTraites = mock();
    private final DemandeSoumiseListener listener = new DemandeSoumiseListener(
            evaluerDemande, JsonMapper.builder().build(), evenementsTraites);

    @Test
    void memoriseLEvenementApresLEvaluation() {
        listener.recevoir(json());

        var ordre = inOrder(evaluerDemande, evenementsTraites);
        ordre.verify(evaluerDemande).evaluer(any());
        ordre.verify(evenementsTraites).memoriser(idEvenement);
    }

    @Test
    void ignoreUnEvenementDejaTraite() {
        when(evenementsTraites.dejaTraite(idEvenement)).thenReturn(true);

        listener.recevoir(json());

        verifyNoInteractions(evaluerDemande);
    }

    @Test
    void neMemorisePasUnEvenementEnEchec() {
        when(evaluerDemande.evaluer(any())).thenThrow(new IllegalStateException("MongoDB est arrêté"));

        assertThatThrownBy(() -> listener.recevoir(json()))
                .isInstanceOf(IllegalStateException.class);

        verify(evenementsTraites, never()).memoriser(any());
    }

    private String json() {
        return """
                {"idEvenement": "%s", "idDemande": "%s", "revenusMensuels": 3000,
                 "chargesMensuelles": 700, "mensualite": 283.07}
                """.formatted(idEvenement, UUID.randomUUID());
    }
}
