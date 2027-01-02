package fr.creditflow.contrat.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

public class Contrat {

    private static final int DELAI_RETRACTATION_EN_JOURS = 14;
    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");

    private final UUID id;
    private final UUID idDemande;
    private final BigDecimal montant;
    private final int dureeEnMois;
    private final BigDecimal tauxAnnuel;
    private final BigDecimal mensualite;
    private StatutContrat statut;
    private String codeSignature;
    private Instant dateSignature;
    private Instant dateRetractation;
    private Instant dateDeblocage;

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
            BigDecimal tauxAnnuel, BigDecimal mensualite, StatutContrat statut,
            String codeSignature, Instant dateSignature, Instant dateRetractation,
            Instant dateDeblocage) {
        Contrat contrat = new Contrat(
                id, idDemande, montant, dureeEnMois, tauxAnnuel, mensualite, statut);
        contrat.codeSignature = codeSignature;
        contrat.dateSignature = dateSignature;
        contrat.dateRetractation = dateRetractation;
        contrat.dateDeblocage = dateDeblocage;
        return contrat;
    }

    /** Prépare la signature : un nouveau code remplace le précédent. */
    public void demanderSignature(String code) {
        verifierASigner();
        codeSignature = code;
    }

    public void signer(String code, Instant date) {
        verifierASigner();
        if (code == null || !code.equals(codeSignature)) {
            throw new CodeSignatureInvalideException();
        }
        statut = StatutContrat.SIGNE;
        dateSignature = date;
        codeSignature = null;
    }

    /** Le jour de la signature ne compte pas : signé le 2, dernier jour le 16. */
    public LocalDate dernierJourRetractation() {
        return dateSignature.atZone(PARIS).toLocalDate().plusDays(DELAI_RETRACTATION_EN_JOURS);
    }

    public void seRetracter(Instant date) {
        if (statut != StatutContrat.SIGNE) {
            throw new RetractationImpossibleException("Seul un contrat signé peut être rétracté");
        }
        LocalDate jourDemande = date.atZone(PARIS).toLocalDate();
        if (jourDemande.isAfter(dernierJourRetractation())) {
            throw new RetractationImpossibleException("Le délai de rétractation est dépassé");
        }
        statut = StatutContrat.RETRACTE;
        dateRetractation = date;
    }

    /** Choix du projet : on attend la fin du délai de rétractation. */
    public boolean peutEtreDebloque(Instant date) {
        if (statut != StatutContrat.SIGNE) {
            return false;
        }
        LocalDate jourDate = date.atZone(PARIS).toLocalDate();
        return jourDate.isAfter(dernierJourRetractation());
    }

    public void debloquerFonds(Instant date) {
        if (!peutEtreDebloque(date)) {
            throw new DeblocageImpossibleException();
        }
        statut = StatutContrat.FONDS_DEBLOQUES;
        dateDeblocage = date;
    }

    private void verifierASigner() {
        if (statut != StatutContrat.A_SIGNER) {
            throw new ContratDejaSigneException();
        }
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
    public String codeSignature() { return codeSignature; }
    public Instant dateSignature() { return dateSignature; }
    public Instant dateRetractation() { return dateRetractation; }
    public Instant dateDeblocage() { return dateDeblocage; }

    @Override
    public boolean equals(Object autre) {
        return autre instanceof Contrat contrat && id.equals(contrat.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
