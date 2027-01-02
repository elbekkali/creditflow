package fr.creditflow.contrat.application.port.in;

public interface DebloquerFondsUseCase {

    /** Débloque les contrats éligibles et retourne leur nombre. */
    int debloquer();
}
