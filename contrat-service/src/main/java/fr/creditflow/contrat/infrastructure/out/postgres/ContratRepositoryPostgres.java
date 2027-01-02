package fr.creditflow.contrat.infrastructure.out.postgres;

import fr.creditflow.contrat.application.port.out.ContratRepository;
import fr.creditflow.contrat.domain.Contrat;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class ContratRepositoryPostgres implements ContratRepository {

    private final ContratJpaRepository jpaRepository;

    ContratRepositoryPostgres(ContratJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void enregistrer(Contrat contrat) {
        jpaRepository.save(ContratEntite.depuis(contrat));
    }

    @Override
    public Optional<Contrat> trouverParId(UUID id) {
        return jpaRepository.findById(id).map(ContratEntite::versDomaine);
    }

    @Override
    public Optional<Contrat> trouverParDemande(UUID idDemande) {
        return jpaRepository.findByIdDemande(idDemande).map(ContratEntite::versDomaine);
    }
}
