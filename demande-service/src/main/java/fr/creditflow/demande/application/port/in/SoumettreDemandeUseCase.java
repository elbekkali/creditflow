package fr.creditflow.demande.application.port.in;

import java.util.UUID;

public interface SoumettreDemandeUseCase {

    UUID soumettre(SoumettreDemandeCommande commande);
}
