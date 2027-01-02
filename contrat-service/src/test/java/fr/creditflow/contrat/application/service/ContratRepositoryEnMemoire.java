package fr.creditflow.contrat.application.service;

import fr.creditflow.contrat.application.port.out.ContratRepository;
import fr.creditflow.contrat.domain.Contrat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

class ContratRepositoryEnMemoire implements ContratRepository {

    final List<Contrat> contrats = new ArrayList<>();

    @Override
    public void enregistrer(Contrat contrat) {
        contrats.remove(contrat);
        contrats.add(contrat);
    }

    @Override
    public Optional<Contrat> trouverParId(UUID id) {
        return contrats.stream()
                .filter(contrat -> contrat.id().equals(id))
                .findFirst();
    }

    @Override
    public Optional<Contrat> trouverParDemande(UUID idDemande) {
        return contrats.stream()
                .filter(contrat -> contrat.idDemande().equals(idDemande))
                .findFirst();
    }
}
