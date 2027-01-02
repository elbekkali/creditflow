package fr.creditflow.demande.domain;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public class Demande {

    private static final BigDecimal MONTANT_MAXIMUM = new BigDecimal("100000");

    private final UUID id;
    private final BigDecimal montant;
    private final int dureeEnMois;
    private final SituationFinanciere situation;
    private StatutDemande statut = StatutDemande.BROUILLON;
    private String motifDecision;

    private Demande(UUID id, BigDecimal montant, int dureeEnMois, SituationFinanciere situation) {
        this.id = id;
        this.montant = montant;
        this.dureeEnMois = dureeEnMois;
        this.situation = situation;
    }

    public static Demande creer(BigDecimal montant, int dureeEnMois, SituationFinanciere situation) {
        if (montant.signum() <= 0) {
            throw new IllegalArgumentException("Le montant doit être supérieur à 0");
        }
        if (montant.compareTo(MONTANT_MAXIMUM) > 0) {
            throw new IllegalArgumentException("Le montant dépasse le maximum autorisé");
        }
        if (dureeEnMois <= 0) {
            throw new IllegalArgumentException("La durée doit être supérieure à 0");
        }
        Objects.requireNonNull(situation, "La situation financière est obligatoire");
        return new Demande(UUID.randomUUID(), montant, dureeEnMois, situation);
    }

    public static Demande reconstituer(
            UUID id, BigDecimal montant, int dureeEnMois,
            SituationFinanciere situation, StatutDemande statut, String motifDecision) {
        Demande demande = new Demande(id, montant, dureeEnMois, situation);
        demande.statut = statut;
        demande.motifDecision = motifDecision;
        return demande;
    }

    public UUID id() { return id; }
    public BigDecimal montant() { return montant; }
    public int dureeEnMois() { return dureeEnMois; }
    public SituationFinanciere situation() { return situation; }
    public StatutDemande statut() { return statut; }
    public String motifDecision() { return motifDecision; }

    public void soumettre() { changerStatut(StatutDemande.SOUMISE); }
    public void mettreAEtude() { changerStatut(StatutDemande.A_ETUDIER); }
    public void accepter() { changerStatut(StatutDemande.ACCEPTEE); }
    public void refuser() { changerStatut(StatutDemande.REFUSEE); }

    /** Résultat du scoring. Un refus automatique conserve son motif. */
    public void appliquerAvis(AvisScoring avis, String motif) {
        switch (avis) {
            case FAVORABLE -> accepter();
            case A_ETUDIER -> mettreAEtude();
            case DEFAVORABLE -> {
                refuser();
                motifDecision = motif;
            }
        }
    }

    /** Décision prise par un conseiller, après l'avis « à étudier » du scoring. */
    public void decider(DecisionConseiller decision, String motif) {
        if (statut != StatutDemande.A_ETUDIER) {
            throw new DecisionImpossibleException();
        }
        if (decision == DecisionConseiller.REFUSER && (motif == null || motif.isBlank())) {
            throw new IllegalArgumentException("Le motif est obligatoire pour un refus");
        }
        switch (decision) {
            case ACCEPTER -> accepter();
            case REFUSER -> refuser();
        }
        motifDecision = motif;
    }

    private void changerStatut(StatutDemande cible) {
        if (!statut.peutPasserA(cible)) {
            throw new TransitionInterditeException(statut, cible);
        }
        statut = cible;
    }

    @Override
    public boolean equals(Object autre) {
        return autre instanceof Demande demande && id.equals(demande.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
