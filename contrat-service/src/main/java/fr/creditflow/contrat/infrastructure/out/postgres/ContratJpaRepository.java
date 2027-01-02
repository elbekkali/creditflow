package fr.creditflow.contrat.infrastructure.out.postgres;

import fr.creditflow.contrat.domain.StatutContrat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface ContratJpaRepository extends JpaRepository<ContratEntite, UUID> {

    Optional<ContratEntite> findByIdDemande(UUID idDemande);

    List<ContratEntite> findByStatut(StatutContrat statut);
}
