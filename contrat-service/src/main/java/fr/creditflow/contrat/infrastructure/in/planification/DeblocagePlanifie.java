package fr.creditflow.contrat.infrastructure.in.planification;

import fr.creditflow.contrat.application.port.in.DebloquerFondsUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DeblocagePlanifie {

    private static final Logger LOG = LoggerFactory.getLogger(DeblocagePlanifie.class);

    private final DebloquerFondsUseCase debloquerFonds;

    public DeblocagePlanifie(DebloquerFondsUseCase debloquerFonds) {
        this.debloquerFonds = debloquerFonds;
    }

    @Scheduled(cron = "${creditflow.deblocage.cron}", zone = "Europe/Paris")
    public void executer() {
        LOG.info("Déblocage des fonds : {} contrat(s)", debloquerFonds.debloquer());
    }
}
