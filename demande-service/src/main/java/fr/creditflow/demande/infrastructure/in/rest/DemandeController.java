package fr.creditflow.demande.infrastructure.in.rest;

import fr.creditflow.demande.application.port.in.SoumettreDemandeCommande;
import fr.creditflow.demande.application.port.in.SoumettreDemandeUseCase;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/demandes")
public class DemandeController {

    private final SoumettreDemandeUseCase soumettreDemande;

    public DemandeController(SoumettreDemandeUseCase soumettreDemande) {
        this.soumettreDemande = soumettreDemande;
    }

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
}
