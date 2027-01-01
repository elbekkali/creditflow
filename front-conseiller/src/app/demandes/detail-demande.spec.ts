import { registerLocaleData } from '@angular/common';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import localeFr from '@angular/common/locales/fr';
import { LOCALE_ID } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Demande, DossierScoring } from './demande.model';
import { DetailDemande } from './detail-demande';

registerLocaleData(localeFr);

const ID = 'dc92b42b-a430-47d9-8f44-3e52aeac0c2b';

const DEMANDE: Demande = { id: ID, statut: 'A_ETUDIER', montant: 15000, dureeEnMois: 60 };

const DOSSIER: DossierScoring = {
  idDemande: ID,
  date: '2027-01-01T20:04:08.165Z',
  revenusMensuels: 3000,
  chargesMensuelles: 1200,
  mensualite: 283.07,
  tauxEndettement: 49.44,
  ficheAuFicp: false,
  seuil: 35,
  plafond: 50,
  avis: 'A_ETUDIER',
  motif: "Taux d'endettement entre le seuil et le plafond",
};

describe('DetailDemande', () => {
  let fixture: ComponentFixture<DetailDemande>;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: LOCALE_ID, useValue: 'fr' },
      ],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(DetailDemande);
    fixture.componentRef.setInput('id', ID);
    fixture.detectChanges();
    http.expectOne(`/api/demandes/${ID}`).flush(DEMANDE);
  });

  afterEach(() => http.verify());

  const scoring = () => http.expectOne(`/api/scorings/${ID}`);

  async function texte(): Promise<string> {
    await fixture.whenStable();
    fixture.detectChanges();
    return fixture.nativeElement.textContent as string;
  }

  it('affiche le crédit, le taux et le motif', async () => {
    scoring().flush(DOSSIER);

    const contenu = await texte();
    expect(contenu).toContain('60 mois');
    expect(contenu).toContain('49,44 %');
    expect(contenu).toContain("Taux d'endettement entre le seuil et le plafond");
    expect(contenu).toContain('Non inscrit');
  });

  it("affiche le motif d'un refus", async () => {
    scoring().flush(DOSSIER);
    expect(await texte()).not.toContain('Motif de la décision');

    fixture.componentRef.setInput('id', 'demande-refusee');
    fixture.detectChanges();
    http.expectOne('/api/scorings/demande-refusee').flush(DOSSIER);
    http.expectOne('/api/demandes/demande-refusee').flush({
      ...DEMANDE,
      statut: 'REFUSEE',
      motifDecision: 'Revenus trop irréguliers',
    });

    const contenu = await texte();
    expect(contenu).toContain('Motif de la décision');
    expect(contenu).toContain('Revenus trop irréguliers');
  });

  it('recharge la demande après la décision', async () => {
    scoring().flush(DOSSIER);
    expect(await texte()).toContain('Votre décision');

    const boutons: HTMLButtonElement[] = [...fixture.nativeElement.querySelectorAll('button')];
    boutons.find((bouton) => bouton.textContent?.includes('Accepter'))!.click();
    http.expectOne(`/api/demandes/${ID}/decision`).flush(null);
    fixture.detectChanges();
    http.expectOne(`/api/demandes/${ID}`).flush({ ...DEMANDE, statut: 'ACCEPTEE' });

    const contenu = await texte();
    expect(contenu).toContain('Acceptée');
    expect(contenu).not.toContain('Votre décision');
  });

  it("indique qu'une demande n'est pas encore évaluée", async () => {
    scoring().flush(null, { status: 404, statusText: 'Introuvable' });

    expect(await texte()).toContain("n'a pas encore été évaluée");
  });

  it('garde la demande visible quand le scoring est en panne', async () => {
    scoring().flush(null, { status: 500, statusText: 'Erreur serveur' });

    const contenu = await texte();
    expect(contenu).toContain('Impossible de charger le scoring');
    expect(contenu).toContain('60 mois');
  });
});
