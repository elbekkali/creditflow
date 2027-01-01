import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, input, output, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { DemandeApi } from './demande-api';
import { Decision } from './demande.model';

@Component({
  selector: 'app-decision-demande',
  imports: [ReactiveFormsModule],
  templateUrl: './decision-demande.html',
  styleUrl: './decision-demande.css',
})
export class DecisionDemande {
  private readonly api = inject(DemandeApi);

  readonly id = input.required<string>();
  readonly decidee = output<void>();

  protected readonly motif = new FormControl('', {
    nonNullable: true,
    validators: [Validators.maxLength(500)],
  });
  protected readonly enCours = signal(false);
  protected readonly erreur = signal('');

  protected accepter(): void {
    this.envoyer('ACCEPTER');
  }

  protected refuser(): void {
    if (!this.motif.value.trim()) {
      this.erreur.set('Le motif est obligatoire pour un refus');
      return;
    }
    this.envoyer('REFUSER');
  }

  private envoyer(decision: Decision): void {
    this.erreur.set('');
    this.enCours.set(true);
    this.api
      .decider(this.id(), decision, this.motif.value.trim())
      .pipe(finalize(() => this.enCours.set(false)))
      .subscribe({
        next: () => this.decidee.emit(),
        error: (erreur: HttpErrorResponse) =>
          this.erreur.set(erreur.error?.detail ?? "La décision n'a pas pu être enregistrée"),
      });
  }
}
