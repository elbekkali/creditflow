package fr.creditflow.demande.infrastructure.in.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.creditflow.demande.infrastructure.config.CasUsageConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(SimulationController.class)
@Import(CasUsageConfiguration.class)
class SimulationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void renvoieLaMensualiteEtLeCoutTotal() throws Exception {
        envoyer("""
                {"montant": 10000, "dureeEnMois": 48}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensualite").value(230.29))
                .andExpect(jsonPath("$.coutTotal").value(1053.92));
    }

    @Test
    void renvoie400SiLeMontantEstNul() throws Exception {
        envoyer("""
                {"montant": 0, "dureeEnMois": 48}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Le montant doit être supérieur à 0"));
    }

    @Test
    void renvoie400SiLeMontantEstAbsent() throws Exception {
        envoyer("""
                {"dureeEnMois": 48}
                """)
                .andExpect(status().isBadRequest());
    }

    private ResultActions envoyer(String json) throws Exception {
        return mockMvc.perform(post("/simulations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }
}
