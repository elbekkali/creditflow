package fr.creditflow.demande.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Active le relais, qui envoie les messages de l'outbox chaque seconde. */
@Configuration
@EnableScheduling
public class OutboxConfiguration {
}
