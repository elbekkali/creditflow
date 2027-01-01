package fr.creditflow.demande.infrastructure.out.postgres;

import fr.creditflow.demande.domain.StatutDemande;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "demande")
class DemandeEntite {

    @Id
    private UUID id;
    private BigDecimal montant;
    private int dureeEnMois;
    private BigDecimal revenusMensuels;
    private BigDecimal chargesMensuelles;
    @Enumerated(EnumType.STRING)
    private StatutDemande statut;
    private String motifDecision;
    @Column(insertable = false, updatable = false)
    private Instant creeLe;

    protected DemandeEntite() {
    }

    DemandeEntite(UUID id, BigDecimal montant, int dureeEnMois,
            BigDecimal revenusMensuels, BigDecimal chargesMensuelles,
            StatutDemande statut, String motifDecision) {
        this.id = id;
        this.montant = montant;
        this.dureeEnMois = dureeEnMois;
        this.revenusMensuels = revenusMensuels;
        this.chargesMensuelles = chargesMensuelles;
        this.statut = statut;
        this.motifDecision = motifDecision;
    }

    UUID getId() { return id; }
    BigDecimal getMontant() { return montant; }
    int getDureeEnMois() { return dureeEnMois; }
    BigDecimal getRevenusMensuels() { return revenusMensuels; }
    BigDecimal getChargesMensuelles() { return chargesMensuelles; }
    StatutDemande getStatut() { return statut; }
    String getMotifDecision() { return motifDecision; }
}
