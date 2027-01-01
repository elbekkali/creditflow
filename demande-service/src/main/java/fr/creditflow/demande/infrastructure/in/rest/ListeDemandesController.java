package fr.creditflow.demande.infrastructure.in.rest;

import fr.creditflow.demande.application.port.in.ListerDemandesUseCase;
import fr.creditflow.demande.application.port.out.PageDemandes;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.StatutDemande;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/demandes")
public class ListeDemandesController {

    private final ListerDemandesUseCase listerDemandes;

    public ListeDemandesController(ListerDemandesUseCase listerDemandes) {
        this.listerDemandes = listerDemandes;
    }

    @Operation(summary = "Lister les demandes, les plus anciennes d'abord")
    @GetMapping
    public PageDemandesReponse lister(
            @RequestParam(required = false) StatutDemande statut,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int taille) {
        PageDemandes resultat = listerDemandes.lister(statut, page, taille);
        List<DemandeReponse> reponses = resultat.demandes().stream().map(this::versReponse).toList();
        return new PageDemandesReponse(
                reponses, resultat.page(), resultat.taille(), resultat.total());
    }

    private DemandeReponse versReponse(Demande demande) {
        return new DemandeReponse(
                demande.id(), demande.statut(), demande.montant(), demande.dureeEnMois());
    }
}
