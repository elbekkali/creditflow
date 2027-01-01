package fr.creditflow.demande.application.service;

import fr.creditflow.demande.application.port.in.SimulerCreditUseCase;
import fr.creditflow.demande.application.port.in.SoumettreDemandeCommande;
import fr.creditflow.demande.application.port.in.SoumettreDemandeUseCase;
import fr.creditflow.demande.application.port.out.DemandeRepository;
import fr.creditflow.demande.application.port.out.PublierEvenement;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.DemandeSoumise;
import fr.creditflow.demande.domain.SituationFinanciere;
import java.math.BigDecimal;
import java.util.UUID;

public class SoumettreDemandeService implements SoumettreDemandeUseCase {

    private final DemandeRepository demandeRepository;
    private final PublierEvenement publierEvenement;
    private final SimulerCreditUseCase simulerCredit;

    public SoumettreDemandeService(
            DemandeRepository demandeRepository,
            PublierEvenement publierEvenement,
            SimulerCreditUseCase simulerCredit) {
        this.demandeRepository = demandeRepository;
        this.publierEvenement = publierEvenement;
        this.simulerCredit = simulerCredit;
    }

    @Override
    public UUID soumettre(SoumettreDemandeCommande commande) {
        SituationFinanciere situation = new SituationFinanciere(
                commande.revenusMensuels(), commande.chargesMensuelles());
        Demande demande = Demande.creer(commande.montant(), commande.dureeEnMois(), situation);
        BigDecimal mensualite = simulerCredit
                .simuler(demande.montant(), demande.dureeEnMois()).mensualite();
        demande.soumettre();
        demandeRepository.enregistrer(demande);
        publierEvenement.publier(DemandeSoumise.depuis(demande, mensualite));
        return demande.id();
    }
}
