package fr.creditflow.demande.domain;

import java.util.UUID;

public sealed interface EvenementDecision permits DemandeAcceptee, DemandeRefusee {

    UUID idEvenement();

    UUID idDemande();
}
