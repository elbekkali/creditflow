package fr.creditflow.scoring.infrastructure.out.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;

interface EvenementTraiteSpringRepository extends MongoRepository<EvenementTraiteDocument, String> {
}
