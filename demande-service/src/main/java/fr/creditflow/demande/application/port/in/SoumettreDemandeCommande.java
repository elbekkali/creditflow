package fr.creditflow.demande.application.port.in;

import java.math.BigDecimal;

public record SoumettreDemandeCommande(
        BigDecimal montant,
        int dureeEnMois,
        BigDecimal revenusMensuels,
        BigDecimal chargesMensuelles) {
}
