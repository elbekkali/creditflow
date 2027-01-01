import { Routes } from '@angular/router';
import { DetailDemande } from './demandes/detail-demande';
import { ListeDemandes } from './demandes/liste-demandes';

export const routes: Routes = [
  { path: 'demandes', component: ListeDemandes },
  { path: 'demandes/:id', component: DetailDemande },
  { path: '**', redirectTo: 'demandes' },
];
