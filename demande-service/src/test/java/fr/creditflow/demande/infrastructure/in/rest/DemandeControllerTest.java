package fr.creditflow.demande.infrastructure.in.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.creditflow.demande.application.port.out.DemandeRepository;
import fr.creditflow.demande.application.port.out.PublierDecision;
import fr.creditflow.demande.application.port.out.PublierEvenement;
import fr.creditflow.demande.domain.DecisionConseiller;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.SituationFinanciere;
import fr.creditflow.demande.infrastructure.config.CasUsageConfiguration;
import fr.creditflow.demande.infrastructure.config.DemandeConfiguration;
import fr.creditflow.demande.infrastructure.out.memoire.DemandeRepositoryMemoire;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(DemandeController.class)
@Import({CasUsageConfiguration.class, DemandeConfiguration.class, DemandeRepositoryMemoire.class,
        SansTransaction.class})
class DemandeControllerTest {

    private static final String DEMANDE_VALIDE = """
            {"montant": 10000, "dureeEnMois": 48,
             "revenusMensuels": 2500, "chargesMensuelles": 600}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PublierDecision publierDecision;

    @MockitoBean
    private PublierEvenement publierEvenement;

    @Test
    void renvoie201EtLIdentifiant() throws Exception {
        envoyer(DEMANDE_VALIDE)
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

    @Test
    void renvoieLaDemandeDeposee() throws Exception {
        String adresse = envoyer(DEMANDE_VALIDE)
                .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get(adresse))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("SOUMISE"))
                .andExpect(jsonPath("$.montant").value(10000));
    }

    @Test
    void renvoie404SiLaDemandeEstInconnue() throws Exception {
        mockMvc.perform(get("/demandes/00000000-0000-0000-0000-000000000000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Cette demande n'existe pas"));
    }

    @Autowired
    private DemandeRepository demandeRepository;

    @Test
    void renvoieLeMotifDUnRefus() throws Exception {
        Demande demande = Demande.creer(new BigDecimal("15000"), 60,
                new SituationFinanciere(new BigDecimal("3000"), new BigDecimal("1200")));
        demande.soumettre();
        demande.mettreAEtude();
        demande.decider(DecisionConseiller.REFUSER, "Revenus trop irréguliers");
        demandeRepository.enregistrer(demande);

        mockMvc.perform(get("/demandes/" + demande.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("REFUSEE"))
                .andExpect(jsonPath("$.motifDecision").value("Revenus trop irréguliers"));
    }

    private ResultActions envoyer(String json) throws Exception {
        return mockMvc.perform(post("/demandes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }
}
