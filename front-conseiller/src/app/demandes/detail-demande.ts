import { CurrencyPipe, DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, input } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { DecisionDemande } from './decision-demande';
import { DemandeApi } from './demande-api';
import { LIBELLES_AVIS, LIBELLES_STATUT } from './demande.model';

@Component({
  selector: 'app-detail-demande',
  imports: [CurrencyPipe, DatePipe, DecimalPipe, DecisionDemande, RouterLink],
  templateUrl: './detail-demande.html',
  styleUrl: './detail-demande.css',
})
export class DetailDemande {
  private readonly api = inject(DemandeApi);

  /** Rempli par le routeur à partir de l'adresse /demandes/:id */
  readonly id = input.required<string>();

  protected readonly libellesStatut = LIBELLES_STATUT;
  protected readonly libellesAvis = LIBELLES_AVIS;

  protected readonly demande = rxResource({
    params: () => this.id(),
    stream: ({ params: id }) => this.api.consulter(id),
  });

  protected readonly scoring = rxResource({
    params: () => this.id(),
    stream: ({ params: id }) => this.api.consulterScoring(id),
  });
}
