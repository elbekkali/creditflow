import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DecisionDemande } from './decision-demande';

const ID = 'dc92b42b-a430-47d9-8f44-3e52aeac0c2b';
const URL = `/api/demandes/${ID}/decision`;

describe('DecisionDemande', () => {
  let fixture: ComponentFixture<DecisionDemande>;
  let http: HttpTestingController;
  let decisions: number;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(DecisionDemande);
    fixture.componentRef.setInput('id', ID);
    decisions = 0;
    fixture.componentInstance.decidee.subscribe(() => decisions++);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  const texte = () => fixture.nativeElement.textContent as string;

  function saisirMotif(motif: string): void {
    const champ: HTMLTextAreaElement = fixture.nativeElement.querySelector('textarea');
    champ.value = motif;
    champ.dispatchEvent(new Event('input'));
  }

  function cliquer(libelle: string): void {
    const boutons: HTMLButtonElement[] = [...fixture.nativeElement.querySelectorAll('button')];
    boutons.find((bouton) => bouton.textContent?.includes(libelle))!.click();
    fixture.detectChanges();
  }

  it('accepte sans motif et prévient la page', () => {
    cliquer('Accepter');

    const requete = http.expectOne(URL);
    expect(requete.request.body).toEqual({ decision: 'ACCEPTER', motif: null });
    requete.flush(null);
    expect(decisions).toBe(1);
  });

  it('refuse avec le motif saisi', () => {
    saisirMotif('  Revenus trop irréguliers ');
    cliquer('Refuser');

    const requete = http.expectOne(URL);
    expect(requete.request.body).toEqual({
      decision: 'REFUSER',
      motif: 'Revenus trop irréguliers',
    });
    requete.flush(null);
    expect(decisions).toBe(1);
  });

  it("n'envoie rien pour un refus sans motif", () => {
    saisirMotif('   ');
    cliquer('Refuser');

    http.expectNone(URL);
    expect(texte()).toContain('Le motif est obligatoire pour un refus');
  });

  it("affiche l'erreur du serveur si un collègue a déjà décidé", () => {
    cliquer('Accepter');
    http
      .expectOne(URL)
      .flush(
        { detail: 'Seule une demande à étudier peut être acceptée ou refusée' },
        { status: 409, statusText: 'Conflict' },
      );
    fixture.detectChanges();

    expect(texte()).toContain('Seule une demande à étudier');
    expect(decisions).toBe(0);
  });
});
