import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, catchError, of, throwError } from 'rxjs';
import { Decision, Demande, DossierScoring, PageDemandes, StatutDemande } from './demande.model';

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

  consulter(id: string): Observable<Demande> {
    return this.http.get<Demande>(`/api/demandes/${id}`);
  }

  decider(id: string, decision: Decision, motif: string): Observable<void> {
    return this.http.post<void>(`/api/demandes/${id}/decision`, {
      decision,
      motif: motif || null,
    });
  }

  /** Renvoie null tant que la demande n'a pas été évaluée. */
  consulterScoring(id: string): Observable<DossierScoring | null> {
    return this.http.get<DossierScoring>(`/api/scorings/${id}`).pipe(
      catchError((erreur: HttpErrorResponse) => {
        if (erreur.status === 404) {
          return of(null);
        }
        return throwError(() => erreur);
      }),
    );
  }
}
