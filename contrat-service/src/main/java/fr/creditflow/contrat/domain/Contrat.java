package fr.creditflow.contrat.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class Contrat {

    private final UUID id;
    private final UUID idDemande;
    private final BigDecimal montant;
    private final int dureeEnMois;
    private final BigDecimal tauxAnnuel;
    private final BigDecimal mensualite;
    private StatutContrat statut;

    private Contrat(UUID id, UUID idDemande, BigDecimal montant, int dureeEnMois,
            BigDecimal tauxAnnuel, BigDecimal mensualite, StatutContrat statut) {
        this.id = id;
        this.idDemande = idDemande;
        this.montant = montant;
        this.dureeEnMois = dureeEnMois;
        this.tauxAnnuel = tauxAnnuel;
        this.mensualite = mensualite;
        this.statut = statut;
    }

    public static Contrat creer(UUID idDemande, BigDecimal montant, int dureeEnMois,
            BigDecimal tauxAnnuel, BigDecimal mensualite) {
        if (montant.signum() <= 0) {
            throw new IllegalArgumentException("Le montant doit être supérieur à 0");
        }
        if (dureeEnMois <= 0) {
            throw new IllegalArgumentException("La durée en mois doit être supérieure à 0");
        }
        return new Contrat(UUID.randomUUID(), idDemande, montant, dureeEnMois,
                tauxAnnuel, mensualite, StatutContrat.A_SIGNER);
    }

    public static Contrat reconstituer(UUID id, UUID idDemande, BigDecimal montant, int dureeEnMois,
            BigDecimal tauxAnnuel, BigDecimal mensualite, StatutContrat statut) {
        return new Contrat(id, idDemande, montant, dureeEnMois, tauxAnnuel, mensualite, statut);
    }

    public List<Echeance> echeancier() {
        return Echeancier.calculer(montant, dureeEnMois, tauxAnnuel, mensualite);
    }

    public UUID id() { return id; }
    public UUID idDemande() { return idDemande; }
    public BigDecimal montant() { return montant; }
    public int dureeEnMois() { return dureeEnMois; }
    public BigDecimal tauxAnnuel() { return tauxAnnuel; }
    public BigDecimal mensualite() { return mensualite; }
    public StatutContrat statut() { return statut; }

    @Override
    public boolean equals(Object autre) {
        return autre instanceof Contrat contrat && id.equals(contrat.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
