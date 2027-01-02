package fr.creditflow.contrat.infrastructure.in.kafka;

import static fr.creditflow.contrat.infrastructure.config.KafkaConfiguration.TOPIC_DEMANDE_ACCEPTEE;

import fr.creditflow.contrat.application.port.in.CreerContratCommande;
import fr.creditflow.contrat.application.port.in.CreerContratUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class DemandeAccepteeListener {

    private static final Logger LOG = LoggerFactory.getLogger(DemandeAccepteeListener.class);

    private final CreerContratUseCase creerContrat;
    private final JsonMapper jsonMapper;

    public DemandeAccepteeListener(CreerContratUseCase creerContrat, JsonMapper jsonMapper) {
        this.creerContrat = creerContrat;
        this.jsonMapper = jsonMapper;
    }

    @KafkaListener(topics = TOPIC_DEMANDE_ACCEPTEE)
    public void recevoir(String json) {
        DemandeAccepteeMessage message = jsonMapper.readValue(json, DemandeAccepteeMessage.class);
        creerContrat.creer(new CreerContratCommande(
                message.idDemande(),
                message.montant(),
                message.dureeEnMois(),
                message.tauxAnnuel(),
                message.mensualite()));
        LOG.info("Contrat prêt pour la demande {}", message.idDemande());
    }
}
