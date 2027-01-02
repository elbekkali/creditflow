package fr.creditflow.contrat.application.port.out;

import fr.creditflow.contrat.domain.FondsDebloques;

public interface PublierFondsDebloques {

    void publier(FondsDebloques evenement);
}
