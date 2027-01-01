package fr.creditflow.demande.infrastructure.out.postgres;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface DemandeJpaRepository extends JpaRepository<DemandeEntite, UUID> {
}
