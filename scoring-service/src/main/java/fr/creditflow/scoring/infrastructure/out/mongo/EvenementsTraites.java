package fr.creditflow.scoring.infrastructure.out.mongo;

import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Component;

/** Mémorise les événements déjà traités. Sans transaction, on mémorise après le traitement. */
@Component
public class EvenementsTraites {

    private final EvenementTraiteSpringRepository springRepository;

    EvenementsTraites(EvenementTraiteSpringRepository springRepository) {
        this.springRepository = springRepository;
    }

    public boolean dejaTraite(UUID idEvenement) {
        return springRepository.existsById(idEvenement.toString());
    }

    public void memoriser(UUID idEvenement) {
        springRepository.save(new EvenementTraiteDocument(idEvenement.toString(), Instant.now()));
    }
}
