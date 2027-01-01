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

    @GetMapping("/{id}")
    public DemandeReponse consulter(@PathVariable UUID id) {
        Demande demande = consulterDemande.consulter(id);
        return new DemandeReponse(
                demande.id(),
                demande.statut(),
                demande.montant(),
                demande.dureeEnMois());
    }
}
