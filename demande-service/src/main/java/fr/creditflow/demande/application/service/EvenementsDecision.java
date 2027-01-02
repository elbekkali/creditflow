package fr.creditflow.demande.application.service;

import fr.creditflow.demande.application.port.in.SimulerCreditUseCase;
import fr.creditflow.demande.domain.Demande;
import fr.creditflow.demande.domain.DemandeAcceptee;
import fr.creditflow.demande.domain.DemandeRefusee;
import fr.creditflow.demande.domain.EvenementDecision;
import java.util.Optional;

/** Crée le même événement, que la décision vienne du scoring ou d'un conseiller. */
class EvenementsDecision {

    private final SimulerCreditUseCase simulerCredit;

    EvenementsDecision(SimulerCreditUseCase simulerCredit) {
        this.simulerCredit = simulerCredit;
    }

    Optional<EvenementDecision> depuis(Demande demande) {
        return switch (demande.statut()) {
            case ACCEPTEE -> Optional.of(DemandeAcceptee.depuis(demande,
                    simulerCredit.simuler(demande.montant(), demande.dureeEnMois())));
            case REFUSEE -> Optional.of(DemandeRefusee.depuis(demande));
            case BROUILLON, SOUMISE, A_ETUDIER -> Optional.empty();
        };
    }
}
