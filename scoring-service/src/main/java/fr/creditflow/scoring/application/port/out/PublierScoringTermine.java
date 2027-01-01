package fr.creditflow.scoring.application.port.out;

import fr.creditflow.scoring.domain.ScoringTermine;

public interface PublierScoringTermine {

    void publier(ScoringTermine evenement);
}
