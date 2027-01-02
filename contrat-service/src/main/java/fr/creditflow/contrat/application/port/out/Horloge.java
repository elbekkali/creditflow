package fr.creditflow.contrat.application.port.out;

import java.time.Instant;

public interface Horloge {

    Instant maintenant();
}
