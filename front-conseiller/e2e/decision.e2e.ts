import { APIRequestContext, Page, expect, test } from '@playwright/test';

const MOTIF = 'Revenus trop irréguliers';

test('un conseiller étudie puis refuse une demande', async ({ page, request }) => {
  const id = await deposerDemandeAEtudier(request);

  await page.goto('/demandes');
  await expect(page.getByRole('heading', { name: 'Demandes de crédit' })).toBeVisible();
  await expect(page.getByRole('table')).toBeVisible();
  await capturer(page, 'liste');

  await page.goto(`/demandes/${id}`);
  await expect(page.getByText('49,44 %')).toBeVisible();
  await capturer(page, 'detail');

  await page.getByRole('button', { name: 'Refuser' }).click();
  await expect(page.getByText('Le motif est obligatoire pour un refus')).toBeVisible();

  await page.getByLabel('Motif').fill(MOTIF);
  await page.getByRole('button', { name: 'Refuser' }).click();

  await expect(page.getByText('Refusée', { exact: true })).toBeVisible();
  await expect(page.getByText(MOTIF)).toBeVisible();
  await expect(page.getByRole('button', { name: 'Refuser' })).toBeHidden();
});

/**
 * Dépose une demande et attend l'avis du scoring, reçu par Kafka.
 * Le FICP simulé refuse environ une demande sur dix : dans ce cas, on recommence.
 */
async function deposerDemandeAEtudier(request: APIRequestContext): Promise<string> {
  for (let essai = 0; essai < 5; essai++) {
    const creation = await request.post('/api/demandes', {
      data: { montant: 15000, dureeEnMois: 60, revenusMensuels: 3000, chargesMensuelles: 1200 },
    });
    expect(creation.status(), 'demande-service répond-il sur le port 8080 ?').toBe(201);
    const { id } = await creation.json();

    await expect
      .poll(() => lireStatut(request, id), {
        message: 'scoring-service est-il démarré ?',
        timeout: 15_000,
      })
      .not.toBe('SOUMISE');

    if ((await lireStatut(request, id)) === 'A_ETUDIER') {
      return id;
    }
  }
  throw new Error('Aucune demande à étudier après 5 essais');
}

async function lireStatut(request: APIRequestContext, id: string): Promise<string> {
  const reponse = await request.get(`/api/demandes/${id}`);
  return (await reponse.json()).statut;
}

/** Met à jour les images du README, seulement avec « npm run captures ». */
async function capturer(page: Page, nom: string): Promise<void> {
  if (process.env['CAPTURES']) {
    await page.screenshot({ path: `../docs/${nom}.png`, fullPage: true });
  }
}
