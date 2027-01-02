package fr.creditflow.demande.infrastructure.in.kafka;

import static fr.creditflow.demande.infrastructure.config.KafkaConfiguration.TOPIC_SCORING_TERMINE;

import fr.creditflow.demande.application.port.in.AppliquerScoringUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ScoringTermineListener {

    private static final Logger LOG = LoggerFactory.getLogger(ScoringTermineListener.class);

    private final AppliquerScoringUseCase appliquerScoring;
    private final JsonMapper jsonMapper;
    private final EvenementsTraites evenementsTraites;

    public ScoringTermineListener(
            AppliquerScoringUseCase appliquerScoring,
            JsonMapper jsonMapper,
            EvenementsTraites evenementsTraites) {
        this.appliquerScoring = appliquerScoring;
        this.jsonMapper = jsonMapper;
        this.evenementsTraites = evenementsTraites;
    }

    @KafkaListener(topics = TOPIC_SCORING_TERMINE)
    @Transactional
    public void recevoir(String json) {
        ScoringTermineMessage message = jsonMapper.readValue(json, ScoringTermineMessage.class);
        if (!evenementsTraites.premiereFois(message.idEvenement())) {
            LOG.info("Événement {} déjà traité, ignoré", message.idEvenement());
            return;
        }
        appliquerScoring.appliquer(message.idDemande(), message.avis(), message.motif());
        LOG.info("Avis {} reçu pour la demande {}", message.avis(), message.idDemande());
    }
}
