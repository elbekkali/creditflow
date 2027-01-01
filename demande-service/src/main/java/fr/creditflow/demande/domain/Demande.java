package fr.creditflow.demande.domain;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.Objects;

public class Demande {

    private static final BigDecimal MONTANT_MAXIMUM = new BigDecimal("100000");

    private final UUID id;
    private final BigDecimal montant;
    private final int dureeEnMois;
    private final SituationFinanciere situation;

    private Demande(UUID id, BigDecimal montant, int dureeEnMois, SituationFinanciere situation) {
        this.id = id;
        this.montant = montant;
        this.dureeEnMois = dureeEnMois;
        this.situation = situation;
    }

    public static Demande creer(BigDecimal montant, int dureeEnMois, SituationFinanciere situation) {
        if (montant.signum() <= 0) {
            throw new IllegalArgumentException("Le montant doit être supérieur à 0");
        }
        if (montant.compareTo(MONTANT_MAXIMUM) > 0) {
            throw new IllegalArgumentException("Le montant dépasse le maximum autorisé");
        }
        if (dureeEnMois <= 0) {
            throw new IllegalArgumentException("La durée doit être supérieure à 0");
        }

        Objects.requireNonNull(situation, "La situation financière est obligatoire");

        return new Demande(UUID.randomUUID(), montant, dureeEnMois, situation);
    }

    public UUID id() { return id; }
    public BigDecimal montant() { return montant; }
    public int dureeEnMois() { return dureeEnMois; }
    public SituationFinanciere situation() { return situation; }

    @Override
    public boolean equals(Object autre) {
        return autre instanceof Demande demande && id.equals(demande.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
