package fr.creditflow.demande.application.service;

import fr.creditflow.demande.application.port.in.SoumettreDemandeCommande;
import fr.creditflow.demande.application.port.in.SoumettreDemandeUseCase;
import fr.creditflow.demande.application.port.out.DemandeRepository;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.SituationFinanciere;
import java.util.UUID;

public class SoumettreDemandeService implements SoumettreDemandeUseCase {

    private final DemandeRepository demandeRepository;

    public SoumettreDemandeService(DemandeRepository demandeRepository) {
        this.demandeRepository = demandeRepository;
    }

    @Override
    public UUID soumettre(SoumettreDemandeCommande commande) {
        SituationFinanciere situation = new SituationFinanciere(commande.revenusMensuels(), commande.chargesMensuelles());
        Demande demande = Demande.creer(commande.montant(), commande.dureeEnMois(), situation);
        demande.soumettre();
        demandeRepository.enregistrer(demande);
        return demande.id();
    }
}
