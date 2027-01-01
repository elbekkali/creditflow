package fr.creditflow.demande.application.port.out;

import fr.creditflow.demande.domain.DemandeSoumise;

public interface PublierEvenement {

    void publier(DemandeSoumise evenement);
}
