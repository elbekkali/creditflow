package fr.creditflow.demande.infrastructure.in.rest;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.creditflow.demande.application.port.in.DeciderDemandeUseCase;
import fr.creditflow.demande.domain.DecisionConseiller;
import fr.creditflow.demande.domain.DecisionImpossibleException;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(DecisionController.class)
class DecisionControllerTest {

    private static final UUID ID = UUID.fromString("dc92b42b-a430-47d9-8f44-3e52aeac0c2b");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeciderDemandeUseCase deciderDemande;

    @Test
    void transmetLaDecision() throws Exception {
        envoyer("""
                {"decision": "REFUSER", "motif": "Revenus trop irréguliers"}
                """)
                .andExpect(status().isNoContent());

        verify(deciderDemande).decider(ID, DecisionConseiller.REFUSER, "Revenus trop irréguliers");
    }

    @Test
    void renvoie400SansDecision() throws Exception {
        envoyer("{}").andExpect(status().isBadRequest());
    }

    @Test
    void renvoie409SiLaDemandeNEstPlusAEtudier() throws Exception {
        doThrow(new DecisionImpossibleException())
                .when(deciderDemande).decider(ID, DecisionConseiller.ACCEPTER, null);

        envoyer("""
                {"decision": "ACCEPTER"}
                """)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("Seule une demande à étudier peut être acceptée ou refusée"));
    }

    private ResultActions envoyer(String json) throws Exception {
        return mockMvc.perform(post("/demandes/" + ID + "/decision")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }
}
