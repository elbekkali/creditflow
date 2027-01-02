package fr.creditflow.scoring.infrastructure.out.mongo;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("evenements_traites")
record EvenementTraiteDocument(@Id String idEvenement, Instant traiteLe) {
}
