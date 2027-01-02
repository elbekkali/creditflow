package fr.creditflow.demande.infrastructure.out.outbox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;

import fr.creditflow.demande.ConteneursDeTest;
import fr.creditflow.demande.application.port.in.SoumettreDemandeCommande;
import fr.creditflow.demande.application.port.in.SoumettreDemandeUseCase;
import fr.creditflow.demande.application.port.out.DemandeRepository;
import fr.creditflow.demande.application.port.out.PublierEvenement;
import fr.creditflow.demande.domain.DemandeSoumise;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
@Import(ConteneursDeTest.class)
class SoumissionAtomiqueTest {

    @Autowired
    private SoumettreDemandeUseCase soumettreDemande;

    @Autowired
    private DemandeRepository repository;

    @MockitoBean
    private PublierEvenement publierEvenement;

    @Test
    void siLEvenementNEstPasEcritLaDemandeNonPlus() {
        AtomicReference<UUID> idDemande = new AtomicReference<>();
        doAnswer(appel -> {
            DemandeSoumise evenement = appel.getArgument(0);
            idDemande.set(evenement.idDemande());
            throw new IllegalStateException("Écriture impossible dans l'outbox");
        }).when(publierEvenement).publier(any());

        assertThatThrownBy(() -> soumettreDemande.soumettre(new SoumettreDemandeCommande(
                new BigDecimal("10000"), 48, new BigDecimal("2500"), new BigDecimal("600"))))
                .isInstanceOf(IllegalStateException.class);

        assertThat(repository.trouverParId(idDemande.get())).isEmpty();
    }
}
