package fr.creditflow.demande.application.service;

import fr.creditflow.demande.application.port.in.ListerDemandesUseCase;
import fr.creditflow.demande.application.port.out.PageDemandes;
import fr.creditflow.demande.application.port.out.RechercherDemandes;
import fr.creditflow.demande.domain.StatutDemande;

public class ListerDemandesService implements ListerDemandesUseCase {

    private static final int TAILLE_MAXIMUM = 100;

    private final RechercherDemandes rechercherDemandes;

    public ListerDemandesService(RechercherDemandes rechercherDemandes) {
        this.rechercherDemandes = rechercherDemandes;
    }

    @Override
    public PageDemandes lister(StatutDemande statut, int page, int taille) {
        if (page < 0) {
            throw new IllegalArgumentException("La page doit être supérieure ou égale à 0");
        }
        if (taille < 1 || taille > TAILLE_MAXIMUM) {
            throw new IllegalArgumentException("La taille doit être comprise entre 1 et 100");
        }
        return rechercherDemandes.rechercher(statut, page, taille);
    }
}
