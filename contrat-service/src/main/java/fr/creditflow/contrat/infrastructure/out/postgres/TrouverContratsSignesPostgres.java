package fr.creditflow.contrat.infrastructure.out.postgres;

import fr.creditflow.contrat.application.port.out.TrouverContratsSignes;
import fr.creditflow.contrat.domain.Contrat;
import fr.creditflow.contrat.domain.StatutContrat;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class TrouverContratsSignesPostgres implements TrouverContratsSignes {

    private final ContratJpaRepository jpaRepository;

    TrouverContratsSignesPostgres(ContratJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Contrat> trouverSignes() {
        return jpaRepository.findByStatut(StatutContrat.SIGNE).stream()
                .map(ContratEntite::versDomaine)
                .toList();
    }
}
