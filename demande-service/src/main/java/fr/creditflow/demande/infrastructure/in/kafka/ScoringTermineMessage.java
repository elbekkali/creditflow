package fr.creditflow.demande.infrastructure.in.kafka;

import fr.creditflow.demande.domain.AvisScoring;
import java.util.UUID;

record ScoringTermineMessage(UUID idEvenement, UUID idDemande, AvisScoring avis, String motif) {
}
