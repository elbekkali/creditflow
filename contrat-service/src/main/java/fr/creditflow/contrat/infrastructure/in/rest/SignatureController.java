package fr.creditflow.contrat.infrastructure.in.rest;

import fr.creditflow.contrat.application.port.in.DemanderCodeSignatureUseCase;
import fr.creditflow.contrat.application.port.in.SignerContratUseCase;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/contrats/{id}")
public class SignatureController {

    private final DemanderCodeSignatureUseCase demanderCode;
    private final SignerContratUseCase signerContrat;

    public SignatureController(
            DemanderCodeSignatureUseCase demanderCode, SignerContratUseCase signerContrat) {
        this.demanderCode = demanderCode;
        this.signerContrat = signerContrat;
    }

    @PostMapping("/code-signature")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void demanderCode(@PathVariable UUID id) {
        demanderCode.demanderCode(id);
    }

    @PostMapping("/signature")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void signer(@PathVariable UUID id, @RequestBody SignatureRequete requete) {
        signerContrat.signer(id, requete.code());
    }
}
