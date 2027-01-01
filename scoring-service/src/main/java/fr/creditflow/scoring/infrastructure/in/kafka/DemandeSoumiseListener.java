package fr.creditflow.scoring.infrastructure.in.kafka;

import fr.creditflow.scoring.application.port.in.DemandeAEvaluer;
import fr.creditflow.scoring.application.port.in.EvaluerDemandeUseCase;
import fr.creditflow.scoring.domain.Evaluation;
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

    public DemandeSoumiseListener(EvaluerDemandeUseCase evaluerDemande, JsonMapper jsonMapper) {
        this.evaluerDemande = evaluerDemande;
        this.jsonMapper = jsonMapper;
    }

    @KafkaListener(topics = "demande-soumise")
    public void recevoir(String json) {
        DemandeSoumiseMessage message = jsonMapper.readValue(json, DemandeSoumiseMessage.class);
        DemandeAEvaluer demande = versDemandeAEvaluer(message);
        Evaluation evaluation = evaluerDemande.evaluer(demande);
        LOG.info("Demande {} évaluée : {}", demande.idDemande(), evaluation);
    }

    private DemandeAEvaluer versDemandeAEvaluer(DemandeSoumiseMessage message) {
        return new DemandeAEvaluer(
                message.idDemande(),
                message.revenusMensuels(),
                message.chargesMensuelles(),
                message.mensualite());
    }
}
