import { CurrencyPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { DemandeApi } from './demande-api';
import { LIBELLES_STATUT, StatutDemande } from './demande.model';

const TAILLE_PAGE = 10;

@Component({
  selector: 'app-liste-demandes',
  imports: [CurrencyPipe, RouterLink],
  templateUrl: './liste-demandes.html',
  styleUrl: './liste-demandes.css',
})
export class ListeDemandes {
  private readonly api = inject(DemandeApi);

  protected readonly libelles = LIBELLES_STATUT;
  protected readonly statuts: StatutDemande[] = ['A_ETUDIER', 'SOUMISE', 'ACCEPTEE', 'REFUSEE'];

  protected readonly statut = signal<StatutDemande | ''>('A_ETUDIER');
  protected readonly page = signal(0);

  protected readonly resultat = rxResource({
    params: () => ({ statut: this.statut(), page: this.page() }),
    stream: ({ params }) => this.api.lister(params.statut, params.page, TAILLE_PAGE),
  });

  protected readonly nombreDePages = computed(() => {
    const total = this.resultat.hasValue() ? this.resultat.value().total : 0;
    return Math.max(1, Math.ceil(total / TAILLE_PAGE));
  });

  protected changerStatut(valeur: string): void {
    this.statut.set(valeur as StatutDemande | '');
    this.page.set(0);
  }

  protected pagePrecedente(): void {
    this.page.update((page) => page - 1);
  }

  protected pageSuivante(): void {
    this.page.update((page) => page + 1);
  }
}
