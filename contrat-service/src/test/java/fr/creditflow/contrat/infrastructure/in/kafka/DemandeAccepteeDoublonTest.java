package fr.creditflow.contrat.infrastructure.in.kafka;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import fr.creditflow.contrat.application.port.in.CreerContratCommande;
import fr.creditflow.contrat.application.port.in.CreerContratUseCase;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class DemandeAccepteeDoublonTest {

    private final UUID idEvenement = UUID.randomUUID();
    private final UUID idDemande = UUID.randomUUID();
    private final CreerContratUseCase creerContrat = mock();
    private final EvenementsTraites evenementsTraites = mock();
    private final DemandeAccepteeListener listener = new DemandeAccepteeListener(
            creerContrat, JsonMapper.builder().build(), evenementsTraites);

    @Test
    void creeLeContratPourUnNouvelEvenement() {
        when(evenementsTraites.premiereFois(idEvenement)).thenReturn(true);

        listener.recevoir(json());

        verify(creerContrat).creer(new CreerContratCommande(idDemande, new BigDecimal("15000"), 60,
                new BigDecimal("5.0"), new BigDecimal("283.07")));
    }

    @Test
    void ignoreUnEvenementDejaTraite() {
        when(evenementsTraites.premiereFois(idEvenement)).thenReturn(false);

        listener.recevoir(json());

        verifyNoInteractions(creerContrat);
    }

    private String json() {
        return """
                {"idEvenement": "%s", "idDemande": "%s",
                 "montant": 15000, "dureeEnMois": 60,
                 "tauxAnnuel": 5.0, "mensualite": 283.07}
                """.formatted(idEvenement, idDemande);
    }
}
