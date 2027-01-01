package fr.creditflow.demande.application.port.out;

import fr.creditflow.demande.domain.EvenementDecision;

public interface PublierDecision {

    void publier(EvenementDecision evenement);
}
