package fr.creditflow.demande.application.port.out;

import fr.creditflow.demande.domain.Demande;
import java.util.List;

public record PageDemandes(List<Demande> demandes, int page, int taille, long total) {
}
