package fr.creditflow.contrat.application.port.out;

import fr.creditflow.contrat.domain.Contrat;
import java.util.List;

public interface TrouverContratsSignes {

    List<Contrat> trouverSignes();
}
