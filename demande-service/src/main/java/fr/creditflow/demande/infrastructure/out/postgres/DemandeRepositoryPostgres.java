package fr.creditflow.demande.infrastructure.out.postgres;

import fr.creditflow.demande.application.port.out.DemandeRepository;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.SituationFinanciere;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class DemandeRepositoryPostgres implements DemandeRepository {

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

    private DemandeEntite versEntite(Demande demande) {
        return new DemandeEntite(
                demande.id(),
                demande.montant(),
                demande.dureeEnMois(),
                demande.situation().revenusMensuels(),
                demande.situation().chargesMensuelles(),
                demande.statut());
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
                entite.getStatut());
    }
}
