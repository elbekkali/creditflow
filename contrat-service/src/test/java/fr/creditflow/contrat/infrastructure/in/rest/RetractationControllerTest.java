package fr.creditflow.contrat.infrastructure.in.rest;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.creditflow.contrat.application.port.in.SeRetracterUseCase;
import fr.creditflow.contrat.domain.ContratIntrouvableException;
import fr.creditflow.contrat.domain.RetractationImpossibleException;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(RetractationController.class)
class RetractationControllerTest {

    private static final UUID ID = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SeRetracterUseCase seRetracter;

    @Test
    void accepteLaRetractation() throws Exception {
        mockMvc.perform(post("/contrats/{id}/retractation", ID))
                .andExpect(status().isNoContent());

        verify(seRetracter).seRetracter(ID);
    }

    @Test
    void renvoie409SiElleEstImpossible() throws Exception {
        doThrow(new RetractationImpossibleException("Le délai de rétractation est dépassé"))
                .when(seRetracter).seRetracter(ID);

        mockMvc.perform(post("/contrats/{id}/retractation", ID))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Le délai de rétractation est dépassé"));
    }

    @Test
    void renvoie404SiLeContratEstInconnu() throws Exception {
        doThrow(new ContratIntrouvableException()).when(seRetracter).seRetracter(ID);

        mockMvc.perform(post("/contrats/{id}/retractation", ID))
                .andExpect(status().isNotFound());
    }
}
