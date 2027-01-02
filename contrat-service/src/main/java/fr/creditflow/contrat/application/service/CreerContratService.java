package fr.creditflow.contrat.application.service;

import fr.creditflow.contrat.application.port.in.CreerContratCommande;
import fr.creditflow.contrat.application.port.in.CreerContratUseCase;
import fr.creditflow.contrat.application.port.out.ContratRepository;
import fr.creditflow.contrat.domain.Contrat;

public class CreerContratService implements CreerContratUseCase {

    private final ContratRepository contratRepository;

    public CreerContratService(ContratRepository contratRepository) {
        this.contratRepository = contratRepository;
    }

    @Override
    public void creer(CreerContratCommande commande) {
        if (contratRepository.trouverParDemande(commande.idDemande()).isPresent()) {
            return;
        }
        Contrat contrat = Contrat.creer(
                commande.idDemande(),
                commande.montant(),
                commande.dureeEnMois(),
                commande.tauxAnnuel(),
                commande.mensualite());
        contratRepository.enregistrer(contrat);
    }
}
