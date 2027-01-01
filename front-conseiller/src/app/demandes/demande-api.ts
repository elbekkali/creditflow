import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { PageDemandes, StatutDemande } from './demande.model';

@Injectable({ providedIn: 'root' })
export class DemandeApi {
  private readonly http = inject(HttpClient);

  lister(statut: StatutDemande | '', page: number, taille: number): Observable<PageDemandes> {
    let params = new HttpParams().set('page', page).set('taille', taille);
    if (statut) {
      params = params.set('statut', statut);
    }
    return this.http.get<PageDemandes>('/api/demandes', { params });
  }
}
