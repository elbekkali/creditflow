package fr.creditflow.scoring.domain;

public record Decision(Avis avis, String motif, Evaluation evaluation) {
}
