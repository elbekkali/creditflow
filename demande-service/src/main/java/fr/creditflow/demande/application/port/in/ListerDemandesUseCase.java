package fr.creditflow.demande.application.port.in;

import fr.creditflow.demande.application.port.out.PageDemandes;
import fr.creditflow.demande.domain.StatutDemande;

public interface ListerDemandesUseCase {

    PageDemandes lister(StatutDemande statut, int page, int taille);
}
