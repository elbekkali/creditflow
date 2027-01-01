import { Routes } from '@angular/router';
import { ListeDemandes } from './demandes/liste-demandes';

export const routes: Routes = [
  { path: 'demandes', component: ListeDemandes },
  { path: '**', redirectTo: 'demandes' },
];
