package fr.creditflow.scoring.application.port.out;

import java.util.UUID;

public interface ConsulterFicp {

    boolean estFiche(UUID idDemande);
}
