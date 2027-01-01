package fr.creditflow.demande.infrastructure.in.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.creditflow.demande.infrastructure.config.DemandeConfiguration;
import fr.creditflow.demande.infrastructure.out.memoire.DemandeRepositoryMemoire;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(DemandeController.class)
@Import({DemandeConfiguration.class, DemandeRepositoryMemoire.class})
class DemandeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void renvoie201EtLIdentifiant() throws Exception {
        envoyer("""
                {"montant": 10000, "dureeEnMois": 48,
                 "revenusMensuels": 2500, "chargesMensuelles": 600}
                """)
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNotEmpty());
    }

    @Test
    void renvoie400SiLeMontantDepasseLeMaximum() throws Exception {
        envoyer("""
                {"montant": 100001, "dureeEnMois": 48,
                 "revenusMensuels": 2500, "chargesMensuelles": 600}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Le montant dépasse le maximum autorisé"));
    }

    @Test
    void renvoie400SiLesRevenusSontAbsents() throws Exception {
        envoyer("""
                {"montant": 10000, "dureeEnMois": 48, "chargesMensuelles": 600}
                """)
                .andExpect(status().isBadRequest());
    }

    private ResultActions envoyer(String json) throws Exception {
        return mockMvc.perform(post("/demandes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }
}
