package fr.creditflow.demande.infrastructure.in.kafka;

import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** Mémorise les événements déjà traités, dans la même transaction que le traitement. */
@Component
class EvenementsTraites {

    private final JdbcClient jdbcClient;

    EvenementsTraites(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    /** Retourne vrai si l'événement est nouveau, et faux s'il a déjà été traité. */
    boolean premiereFois(UUID idEvenement) {
        int lignesAjoutees = jdbcClient
                .sql("INSERT INTO evenement_traite (id_evenement) VALUES (?) ON CONFLICT DO NOTHING")
                .param(idEvenement)
                .update();
        return lignesAjoutees == 1;
    }
}
