export type StatutDemande = 'BROUILLON' | 'SOUMISE' | 'A_ETUDIER' | 'ACCEPTEE' | 'REFUSEE';

export const LIBELLES_STATUT: Record<StatutDemande, string> = {
  BROUILLON: 'Brouillon',
  SOUMISE: 'Soumise',
  A_ETUDIER: 'À étudier',
  ACCEPTEE: 'Acceptée',
  REFUSEE: 'Refusée',
};

export interface Demande {
  id: string;
  statut: StatutDemande;
  montant: number;
  dureeEnMois: number;
}

export interface PageDemandes {
  demandes: Demande[];
  page: number;
  taille: number;
  total: number;
}
