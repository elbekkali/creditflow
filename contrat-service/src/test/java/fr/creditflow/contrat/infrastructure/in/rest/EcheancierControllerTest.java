package fr.creditflow.contrat.infrastructure.in.rest;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.creditflow.contrat.application.port.in.ConsulterEcheancierUseCase;
import fr.creditflow.contrat.domain.ContratIntrouvableException;
import fr.creditflow.contrat.domain.Echeance;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EcheancierController.class)
class EcheancierControllerTest {

    private static final UUID ID_CONTRAT = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConsulterEcheancierUseCase consulterEcheancier;

    @Test
    void renvoieLesEcheances() throws Exception {
        when(consulterEcheancier.consulterEcheancier(ID_CONTRAT)).thenReturn(List.of(
                new Echeance(1, new BigDecimal("230.29"), new BigDecimal("41.67"),
                        new BigDecimal("188.62"), new BigDecimal("9811.38"))));

        mockMvc.perform(get("/contrats/{id}/echeancier", ID_CONTRAT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].numero").value(1))
                .andExpect(jsonPath("$[0].capital").value(188.62));
    }

    @Test
    void renvoie404SiLeContratEstInconnu() throws Exception {
        when(consulterEcheancier.consulterEcheancier(ID_CONTRAT))
                .thenThrow(new ContratIntrouvableException());

        mockMvc.perform(get("/contrats/{id}/echeancier", ID_CONTRAT))
                .andExpect(status().isNotFound());
    }
}
