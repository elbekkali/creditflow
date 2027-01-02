package fr.creditflow.contrat.application.service;

import fr.creditflow.contrat.application.port.in.DebloquerFondsUseCase;
import fr.creditflow.contrat.application.port.out.ContratRepository;
import fr.creditflow.contrat.application.port.out.Horloge;
import fr.creditflow.contrat.application.port.out.PublierFondsDebloques;
import fr.creditflow.contrat.application.port.out.TrouverContratsSignes;
import fr.creditflow.contrat.domain.Contrat;
import fr.creditflow.contrat.domain.FondsDebloques;
import java.time.Instant;

public class DebloquerFondsService implements DebloquerFondsUseCase {

    private final TrouverContratsSignes trouverContratsSignes;
    private final ContratRepository contratRepository;
    private final PublierFondsDebloques publierFondsDebloques;
    private final Horloge horloge;

    public DebloquerFondsService(
            TrouverContratsSignes trouverContratsSignes,
            ContratRepository contratRepository,
            PublierFondsDebloques publierFondsDebloques,
            Horloge horloge) {
        this.trouverContratsSignes = trouverContratsSignes;
        this.contratRepository = contratRepository;
        this.publierFondsDebloques = publierFondsDebloques;
        this.horloge = horloge;
    }

    @Override
    public int debloquer() {
        Instant maintenant = horloge.maintenant();
        int nombre = 0;
        for (Contrat contrat : trouverContratsSignes.trouverSignes()) {
            if (contrat.peutEtreDebloque(maintenant)) {
                contrat.debloquerFonds(maintenant);
                contratRepository.enregistrer(contrat);
                publierFondsDebloques.publier(FondsDebloques.depuis(contrat));
                nombre++;
            }
        }
        return nombre;
    }
}
