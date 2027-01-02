package fr.creditflow.demande.infrastructure.out.outbox;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Un message à envoyer à Kafka, écrit dans la même transaction que les données. */
@Entity
@Table(name = "outbox")
class MessageOutbox {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String topic;
    private String cle;
    private String contenu;
    private Instant creeLe;
    private Instant envoyeLe;

    protected MessageOutbox() {
    }

    MessageOutbox(String topic, String cle, String contenu) {
        this.topic = topic;
        this.cle = cle;
        this.contenu = contenu;
        this.creeLe = Instant.now();
    }

    String topic() { return topic; }
    String cle() { return cle; }
    String contenu() { return contenu; }
    boolean estEnvoye() { return envoyeLe != null; }

    void marquerEnvoye() {
        envoyeLe = Instant.now();
    }
}
