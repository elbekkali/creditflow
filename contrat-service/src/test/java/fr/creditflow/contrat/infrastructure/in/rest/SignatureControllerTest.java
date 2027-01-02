package fr.creditflow.contrat.infrastructure.in.rest;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.creditflow.contrat.application.port.in.DemanderCodeSignatureUseCase;
import fr.creditflow.contrat.application.port.in.SignerContratUseCase;
import fr.creditflow.contrat.domain.CodeSignatureInvalideException;
import fr.creditflow.contrat.domain.ContratDejaSigneException;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(SignatureController.class)
class SignatureControllerTest {

    private static final UUID ID = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DemanderCodeSignatureUseCase demanderCode;

    @MockitoBean
    private SignerContratUseCase signerContrat;

    @Test
    void demandeUnCode() throws Exception {
        mockMvc.perform(post("/contrats/{id}/code-signature", ID))
                .andExpect(status().isNoContent());

        verify(demanderCode).demanderCode(ID);
    }

    @Test
    void signeLeContrat() throws Exception {
        signer().andExpect(status().isNoContent());

        verify(signerContrat).signer(ID, "123456");
    }

    @Test
    void renvoie400SiLeCodeEstInvalide() throws Exception {
        doThrow(new CodeSignatureInvalideException()).when(signerContrat).signer(ID, "123456");

        signer().andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Le code de signature est invalide"));
    }

    @Test
    void renvoie409SiLeContratEstDejaSigne() throws Exception {
        doThrow(new ContratDejaSigneException()).when(signerContrat).signer(ID, "123456");

        signer().andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Le contrat est déjà signé"));
    }

    private ResultActions signer() throws Exception {
        return mockMvc.perform(post("/contrats/{id}/signature", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\": \"123456\"}"));
    }
}
