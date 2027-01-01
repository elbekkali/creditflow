package fr.creditflow.demande.infrastructure.in.rest;

import fr.creditflow.demande.application.port.in.ConsulterDemandeUseCase;
import fr.creditflow.demande.application.port.in.SoumettreDemandeCommande;
import fr.creditflow.demande.application.port.in.SoumettreDemandeUseCase;
import fr.creditflow.demande.domain.Demande;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.ProblemDetail;

@RestController
@RequestMapping("/demandes")
public class DemandeController {

    private final SoumettreDemandeUseCase soumettreDemande;
    private final ConsulterDemandeUseCase consulterDemande;

    public DemandeController(
            SoumettreDemandeUseCase soumettreDemande,
            ConsulterDemandeUseCase consulterDemande) {
        this.soumettreDemande = soumettreDemande;
        this.consulterDemande = consulterDemande;
    }

    @Operation(summary = "Déposer une demande de crédit")
    @ApiResponse(responseCode = "201", description = "Demande créée")
    @PostMapping
    public ResponseEntity<DemandeCreeeReponse> soumettre(@Valid @RequestBody DemandeRequete requete) {
        SoumettreDemandeCommande commande = new SoumettreDemandeCommande(
                requete.montant(),
                requete.dureeEnMois(),
                requete.revenusMensuels(),
                requete.chargesMensuelles());
        UUID id = soumettreDemande.soumettre(commande);
        return ResponseEntity
                .created(URI.create("/demandes/" + id))
                .body(new DemandeCreeeReponse(id));
    }

    @Operation(summary = "Consulter une demande de crédit")
    @ApiResponse(responseCode = "200", description = "Demande trouvée")
    @ApiResponse(responseCode = "404", description = "Demande inconnue",
        content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{id}")
    public DetailDemandeReponse consulter(@PathVariable UUID id) {
        Demande demande = consulterDemande.consulter(id);
        return new DetailDemandeReponse(
                demande.id(),
                demande.statut(),
                demande.montant(),
                demande.dureeEnMois(),
                demande.motifDecision());
    }
}
