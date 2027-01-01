package fr.creditflow.scoring.infrastructure.out.ficp;

import fr.creditflow.scoring.application.port.out.ConsulterFicp;
import java.util.UUID;
import org.springframework.stereotype.Component;

/** FICP fictif : environ une demande sur dix est fichée. Aucune donnée réelle. */
@Component
public class FicpSimule implements ConsulterFicp {

    @Override
    public boolean estFiche(UUID idDemande) {
        return Math.floorMod(idDemande.hashCode(), 10) == 0;
    }
}
