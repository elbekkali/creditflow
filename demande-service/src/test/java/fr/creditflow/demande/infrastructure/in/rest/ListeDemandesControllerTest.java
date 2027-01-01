package fr.creditflow.demande.infrastructure.in.rest;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.creditflow.demande.application.port.in.ListerDemandesUseCase;
import fr.creditflow.demande.application.port.out.PageDemandes;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.SituationFinanciere;
import fr.creditflow.demande.domain.StatutDemande;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ListeDemandesController.class)
class ListeDemandesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ListerDemandesUseCase listerDemandes;

    @Test
    void renvoieUnePageDeDemandes() throws Exception {
        Demande demande = Demande.creer(new BigDecimal("15000"), 60,
                new SituationFinanciere(new BigDecimal("3000"), new BigDecimal("1200")));
        demande.soumettre();
        demande.mettreAEtude();
        when(listerDemandes.lister(StatutDemande.A_ETUDIER, 0, 20))
                .thenReturn(new PageDemandes(List.of(demande), 0, 20, 1));

        mockMvc.perform(get("/demandes?statut=A_ETUDIER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.demandes[0].id").value(demande.id().toString()))
                .andExpect(jsonPath("$.demandes[0].statut").value("A_ETUDIER"));
    }

    @Test
    void renvoie400SiLeStatutNExistePas() throws Exception {
        mockMvc.perform(get("/demandes?statut=INCONNU"))
                .andExpect(status().isBadRequest());
    }
}
