package fr.creditflow.demande.application.port.out;

import fr.creditflow.demande.domain.StatutDemande;

public interface RechercherDemandes {

    /** Un statut null signifie « tous les statuts ». */
    PageDemandes rechercher(StatutDemande statut, int page, int taille);
}
