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
  /** Présent seulement dans le détail d'une demande. */
  motifDecision?: string | null;
}

export interface PageDemandes {
  demandes: Demande[];
  page: number;
  taille: number;
  total: number;
}

export type Decision = 'ACCEPTER' | 'REFUSER';

export type Avis = 'FAVORABLE' | 'A_ETUDIER' | 'DEFAVORABLE';

export const LIBELLES_AVIS: Record<Avis, string> = {
  FAVORABLE: 'Favorable',
  A_ETUDIER: 'À étudier',
  DEFAVORABLE: 'Défavorable',
};

export interface DossierScoring {
  idDemande: string;
  date: string;
  revenusMensuels: number;
  chargesMensuelles: number;
  mensualite: number;
  tauxEndettement: number;
  ficheAuFicp: boolean;
  seuil: number;
  plafond: number;
  avis: Avis;
  motif: string;
}
