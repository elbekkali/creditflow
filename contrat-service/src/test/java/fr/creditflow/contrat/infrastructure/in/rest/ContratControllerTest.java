package fr.creditflow.contrat.infrastructure.in.rest;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.creditflow.contrat.application.port.in.ConsulterContratUseCase;
import fr.creditflow.contrat.domain.Contrat;
import fr.creditflow.contrat.domain.ContratIntrouvableException;
import fr.creditflow.contrat.domain.StatutContrat;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ContratController.class)
class ContratControllerTest {

    private static final UUID ID_DEMANDE = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConsulterContratUseCase consulterContrat;

    @Test
    void renvoieLeContratDeLaDemande() throws Exception {
        when(consulterContrat.consulterParDemande(ID_DEMANDE)).thenReturn(Contrat.reconstituer(
                UUID.randomUUID(), ID_DEMANDE, new BigDecimal("15000"), 60,
                new BigDecimal("5"), new BigDecimal("283.07"), StatutContrat.A_SIGNER,
                null, null, null, null));

        mockMvc.perform(get("/contrats").param("idDemande", ID_DEMANDE.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensualite").value(283.07))
                .andExpect(jsonPath("$.statut").value("A_SIGNER"));
    }

    @Test
    void renvoie404SansContrat() throws Exception {
        when(consulterContrat.consulterParDemande(ID_DEMANDE))
                .thenThrow(new ContratIntrouvableException());

        mockMvc.perform(get("/contrats").param("idDemande", ID_DEMANDE.toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Contrat introuvable"));
    }
}
