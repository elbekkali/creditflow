package fr.creditflow.demande.infrastructure.in.rest;

import java.util.List;

public record PageDemandesReponse(
        List<DemandeReponse> demandes,
        int page,
        int taille,
        long total) {
}
