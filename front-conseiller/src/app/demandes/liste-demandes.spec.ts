import { registerLocaleData } from '@angular/common';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import localeFr from '@angular/common/locales/fr';
import { LOCALE_ID } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Demande } from './demande.model';
import { ListeDemandes } from './liste-demandes';

registerLocaleData(localeFr);

const DEMANDE: Demande = {
  id: 'dc92b42b-a430-47d9-8f44-3e52aeac0c2b',
  statut: 'A_ETUDIER',
  montant: 15000,
  dureeEnMois: 60,
};

describe('ListeDemandes', () => {
  let fixture: ComponentFixture<ListeDemandes>;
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
    fixture = TestBed.createComponent(ListeDemandes);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  const texte = () => fixture.nativeElement.textContent as string;

  async function repondre(url: string, demandes: Demande[], total: number): Promise<void> {
    http.expectOne(url).flush({ demandes, page: 0, taille: 10, total });
    await fixture.whenStable();
    fixture.detectChanges();
  }

  function cliquer(libelle: string): void {
    const boutons: HTMLButtonElement[] = [...fixture.nativeElement.querySelectorAll('button')];
    boutons.find((bouton) => bouton.textContent?.includes(libelle))!.click();
    fixture.detectChanges();
  }

  it('affiche les demandes à étudier', async () => {
    expect(texte()).toContain('Chargement');

    await repondre('/api/demandes?page=0&taille=10&statut=A_ETUDIER', [DEMANDE], 1);

    expect(texte()).toContain('dc92b42b');
    expect(texte()).toContain('60 mois');
  });

  it('mène au détail de la demande', async () => {
    await repondre('/api/demandes?page=0&taille=10&statut=A_ETUDIER', [DEMANDE], 1);

    const lien: HTMLAnchorElement | null = fixture.nativeElement.querySelector('tbody a');
    expect(lien?.getAttribute('href')).toBe('/demandes/' + DEMANDE.id);
  });

  it('affiche un message quand la liste est vide', async () => {
    await repondre('/api/demandes?page=0&taille=10&statut=A_ETUDIER', [], 0);

    expect(texte()).toContain('Aucune demande');
  });

  it("affiche une erreur quand l'API ne répond pas", async () => {
    http
      .expectOne('/api/demandes?page=0&taille=10&statut=A_ETUDIER')
      .flush(null, { status: 500, statusText: 'Erreur serveur' });
    await fixture.whenStable();
    fixture.detectChanges();

    expect(texte()).toContain('Impossible de charger les demandes');
  });

  it('calcule le nombre de pages', async () => {
    await repondre('/api/demandes?page=0&taille=10&statut=A_ETUDIER', [DEMANDE], 25);

    expect(texte()).toContain('Page 1 sur 3');
  });

  it('revient à la première page quand le statut change', async () => {
    await repondre('/api/demandes?page=0&taille=10&statut=A_ETUDIER', [DEMANDE], 25);
    cliquer('Suivant');
    await repondre('/api/demandes?page=1&taille=10&statut=A_ETUDIER', [DEMANDE], 25);

    const choix: HTMLSelectElement = fixture.nativeElement.querySelector('select');
    choix.value = 'ACCEPTEE';
    choix.dispatchEvent(new Event('change'));
    fixture.detectChanges();

    await repondre('/api/demandes?page=0&taille=10&statut=ACCEPTEE', [], 0);
  });
});
