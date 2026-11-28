import { Routes } from '@angular/router';
import { AccueilComponent } from './features/accueil/accueil.component';
import { CotisationsComponent } from './features/cotisations/cotisations.component';
import { TresorerieComponent } from './features/tresorerie/tresorerie.component';
import { RubriquesGestionComponent } from './features/rubriques-gestion/rubriques-gestion.component';
import { ConnexionComponent } from './features/connexion/connexion.component';
import { tresorerieGuard } from './core/guards/tresorerie.guard';
import { adminGuard } from './core/guards/admin.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'accueil', pathMatch: 'full' },
  { path: 'accueil', component: AccueilComponent },
  { path: 'cotisations', component: CotisationsComponent },
  { path: 'connexion', component: ConnexionComponent },
  { path: 'login', redirectTo: 'connexion' },
  { path: 'gestion-rubriques', component: RubriquesGestionComponent, canActivate: [tresorerieGuard] },
  { path: 'tresorerie', component: TresorerieComponent, canActivate: [tresorerieGuard] },
  { path: 'tresorerie/soldes', component: TresorerieComponent, canActivate: [tresorerieGuard] },
  { path: 'tresorerie/historique', component: TresorerieComponent, canActivate: [tresorerieGuard] },
  { path: 'tresorerie/comptes', component: TresorerieComponent, canActivate: [tresorerieGuard, adminGuard] },
  { path: 'tresorerie/rubriques', component: RubriquesGestionComponent, canActivate: [tresorerieGuard] },
  { path: '**', redirectTo: 'accueil' }
];
