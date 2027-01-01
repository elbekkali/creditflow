package fr.creditflow.scoring.infrastructure.out.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;

interface DossierScoringSpringRepository extends MongoRepository<DossierScoringDocument, String> {
}
