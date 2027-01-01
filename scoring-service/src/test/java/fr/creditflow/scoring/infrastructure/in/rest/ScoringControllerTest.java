package fr.creditflow.scoring.infrastructure.in.rest;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.creditflow.scoring.application.port.in.ConsulterDossierUseCase;
import fr.creditflow.scoring.application.port.in.DemandeAEvaluer;
import fr.creditflow.scoring.application.port.out.DossierScoring;
import fr.creditflow.scoring.domain.Avis;
import fr.creditflow.scoring.domain.Decision;
import fr.creditflow.scoring.domain.DossierIntrouvableException;
import fr.creditflow.scoring.domain.Evaluation;
import fr.creditflow.scoring.domain.ReglesOctroi;
import fr.creditflow.scoring.domain.TauxEndettement;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ScoringController.class)
class ScoringControllerTest {

    private static final UUID ID = UUID.fromString("dc92b42b-a430-47d9-8f44-3e52aeac0c2b");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConsulterDossierUseCase consulterDossier;

    @Test
    void renvoieLeTauxEtLeMotif() throws Exception {
        when(consulterDossier.consulter(ID)).thenReturn(new DossierScoring(
                Instant.now(),
                new DemandeAEvaluer(ID,
                        new BigDecimal("3000"), new BigDecimal("1200"), new BigDecimal("283.07")),
                new ReglesOctroi(new BigDecimal("35"), new BigDecimal("50")),
                new Decision(Avis.A_ETUDIER, "Taux intermédiaire",
                        new Evaluation(new TauxEndettement(new BigDecimal("49.44")), false))));

        mockMvc.perform(get("/scorings/" + ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tauxEndettement").value(49.44))
                .andExpect(jsonPath("$.avis").value("A_ETUDIER"))
                .andExpect(jsonPath("$.motif").value("Taux intermédiaire"));
    }

    @Test
    void renvoie404SansDossier() throws Exception {
        when(consulterDossier.consulter(ID)).thenThrow(new DossierIntrouvableException());

        mockMvc.perform(get("/scorings/" + ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Aucun scoring pour cette demande"));
    }
}
