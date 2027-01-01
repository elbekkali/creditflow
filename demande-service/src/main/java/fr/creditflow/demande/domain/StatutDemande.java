package fr.creditflow.demande.domain;

public enum StatutDemande {
    BROUILLON, SOUMISE, A_ETUDIER, ACCEPTEE, REFUSEE;

    public boolean peutPasserA(StatutDemande cible) {
        return switch (this) {
            case BROUILLON -> cible == SOUMISE;
            case SOUMISE -> cible == A_ETUDIER || cible == ACCEPTEE || cible == REFUSEE;
            case A_ETUDIER -> cible == ACCEPTEE || cible == REFUSEE;
            case ACCEPTEE, REFUSEE -> false;
        };
    }
}
