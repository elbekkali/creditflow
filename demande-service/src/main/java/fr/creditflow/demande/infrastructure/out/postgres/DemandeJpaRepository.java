package fr.creditflow.demande.infrastructure.out.postgres;

import fr.creditflow.demande.domain.StatutDemande;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

interface DemandeJpaRepository extends JpaRepository<DemandeEntite, UUID> {

    Page<DemandeEntite> findByStatut(StatutDemande statut, Pageable pagination);
}
