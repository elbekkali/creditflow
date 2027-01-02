package fr.creditflow.contrat.infrastructure.out.postgres;

import fr.creditflow.contrat.domain.Contrat;
import fr.creditflow.contrat.domain.StatutContrat;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "contrat")
class ContratEntite {

    @Id
    private UUID id;
    private UUID idDemande;
    private BigDecimal montant;
    private int dureeEnMois;
    private BigDecimal tauxAnnuel;
    private BigDecimal mensualite;
    @Enumerated(EnumType.STRING)
    private StatutContrat statut;
    private String codeSignature;
    private Instant dateSignature;
    private Instant dateRetractation;
    private Instant dateDeblocage;

    protected ContratEntite() {
    }

    static ContratEntite depuis(Contrat contrat) {
        ContratEntite entite = new ContratEntite();
        entite.id = contrat.id();
        entite.idDemande = contrat.idDemande();
        entite.montant = contrat.montant();
        entite.dureeEnMois = contrat.dureeEnMois();
        entite.tauxAnnuel = contrat.tauxAnnuel();
        entite.mensualite = contrat.mensualite();
        entite.statut = contrat.statut();
        entite.codeSignature = contrat.codeSignature();
        entite.dateSignature = contrat.dateSignature();
        entite.dateRetractation = contrat.dateRetractation();
        entite.dateDeblocage = contrat.dateDeblocage();
        return entite;
    }

    Contrat versDomaine() {
        return Contrat.reconstituer(
                id, idDemande, montant, dureeEnMois, tauxAnnuel, mensualite, statut,
                codeSignature, dateSignature, dateRetractation, dateDeblocage);
    }
}
