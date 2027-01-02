package fr.creditflow.demande.infrastructure.in.kafka;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import fr.creditflow.demande.application.port.in.AppliquerScoringUseCase;
import fr.creditflow.demande.domain.AvisScoring;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class ScoringTermineDoublonTest {

    private final UUID idEvenement = UUID.randomUUID();
    private final UUID idDemande = UUID.randomUUID();
    private final AppliquerScoringUseCase appliquerScoring = mock();
    private final EvenementsTraites evenementsTraites = mock();
    private final ScoringTermineListener listener = new ScoringTermineListener(
            appliquerScoring, JsonMapper.builder().build(), evenementsTraites);

    @Test
    void traiteUnNouvelEvenement() {
        when(evenementsTraites.premiereFois(idEvenement)).thenReturn(true);

        listener.recevoir(json());

        verify(appliquerScoring).appliquer(idDemande, AvisScoring.FAVORABLE, "Taux acceptable");
    }

    @Test
    void ignoreUnEvenementDejaTraite() {
        when(evenementsTraites.premiereFois(idEvenement)).thenReturn(false);

        listener.recevoir(json());

        verifyNoInteractions(appliquerScoring);
    }

    private String json() {
        return """
                {"idEvenement": "%s", "idDemande": "%s",
                 "avis": "FAVORABLE", "motif": "Taux acceptable"}
                """.formatted(idEvenement, idDemande);
    }
}
