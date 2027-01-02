package fr.creditflow.scoring.infrastructure.in.kafka;

import fr.creditflow.scoring.application.port.in.DemandeAEvaluer;
import fr.creditflow.scoring.application.port.in.EvaluerDemandeUseCase;
import fr.creditflow.scoring.domain.Decision;
import fr.creditflow.scoring.infrastructure.out.mongo.EvenementsTraites;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class DemandeSoumiseListener {

    private static final Logger LOG = LoggerFactory.getLogger(DemandeSoumiseListener.class);

    private final EvaluerDemandeUseCase evaluerDemande;
    private final JsonMapper jsonMapper;
    private final EvenementsTraites evenementsTraites;

    public DemandeSoumiseListener(
            EvaluerDemandeUseCase evaluerDemande,
            JsonMapper jsonMapper,
            EvenementsTraites evenementsTraites) {
        this.evaluerDemande = evaluerDemande;
        this.jsonMapper = jsonMapper;
        this.evenementsTraites = evenementsTraites;
    }

    @KafkaListener(topics = "demande-soumise")
    public void recevoir(String json) {
        DemandeSoumiseMessage message = jsonMapper.readValue(json, DemandeSoumiseMessage.class);
        if (evenementsTraites.dejaTraite(message.idEvenement())) {
            LOG.info("Événement {} déjà traité, ignoré", message.idEvenement());
            return;
        }

        DemandeAEvaluer demande = versDemandeAEvaluer(message);
        Decision decision = evaluerDemande.evaluer(demande);
        LOG.info("Demande {} évaluée : {}", demande.idDemande(), decision);
        evenementsTraites.memoriser(message.idEvenement());
    }

    private DemandeAEvaluer versDemandeAEvaluer(DemandeSoumiseMessage message) {
        return new DemandeAEvaluer(
                message.idDemande(),
                message.revenusMensuels(),
                message.chargesMensuelles(),
                message.mensualite());
    }
}
