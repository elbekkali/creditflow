package fr.creditflow.demande.infrastructure.out.postgres;

import fr.creditflow.demande.application.port.out.DemandeRepository;
import fr.creditflow.demande.application.port.out.PageDemandes;
import fr.creditflow.demande.application.port.out.RechercherDemandes;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.SituationFinanciere;
import fr.creditflow.demande.domain.StatutDemande;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
public class DemandeRepositoryPostgres implements DemandeRepository, RechercherDemandes {

    private final DemandeJpaRepository jpaRepository;

    DemandeRepositoryPostgres(DemandeJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void enregistrer(Demande demande) {
        jpaRepository.save(versEntite(demande));
    }

    @Override
    public Optional<Demande> trouverParId(UUID id) {
        return jpaRepository.findById(id).map(this::versDomaine);
    }

    @Override
    public PageDemandes rechercher(StatutDemande statut, int page, int taille) {
        Pageable pagination = PageRequest.of(page, taille, Sort.by("creeLe", "id"));
        Page<DemandeEntite> resultat = statut == null
                ? jpaRepository.findAll(pagination)
                : jpaRepository.findByStatut(statut, pagination);
        return new PageDemandes(
                resultat.getContent().stream().map(this::versDomaine).toList(),
                page,
                taille,
                resultat.getTotalElements());
    }

    private DemandeEntite versEntite(Demande demande) {
        return new DemandeEntite(
                demande.id(),
                demande.montant(),
                demande.dureeEnMois(),
                demande.situation().revenusMensuels(),
                demande.situation().chargesMensuelles(),
                demande.statut(),
                demande.motifDecision());
    }

    private Demande versDomaine(DemandeEntite entite) {
        SituationFinanciere situation = new SituationFinanciere(
                entite.getRevenusMensuels(),
                entite.getChargesMensuelles());
        return Demande.reconstituer(
                entite.getId(),
                entite.getMontant(),
                entite.getDureeEnMois(),
                situation,
                entite.getStatut(),
                entite.getMotifDecision());
    }
}
