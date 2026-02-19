import { Routes } from '@angular/router';
import {AdminDashComponent} from './features/administrateur/admin-dash/admin-dash.component';
import {LoginComponent} from './core/auth/login/login.component';
import {RhDashComponent} from './features/ressource-humaine/rh-dash/rh-dash.component';
import {ManagerDashComponent} from './features/manager/manager-dash/manager-dash.component';
import {EmployeDashComponent} from './features/employe/employe-dash/employe-dash.component';
import {GererEmployesComponent} from './features/administrateur/gerer-employes/gerer-employes.component';
import {StatsComponent} from './features/administrateur/stats/stats.component';
import {GererPostesComponent} from './features/administrateur/gerer-postes/gerer-postes.component';
import {JournalAuditComponent} from './features/administrateur/journal-audit/journal-audit.component';
import { RegleConfigurationComponent} from './features/administrateur/regle-configuration/regle-configuration.component';
import {EmployeStatsComponent} from './features/employe/employe-stats/employe-stats.component';
import {EmployePointageComponent} from './features/employe/employe-pointage/employe-pointage.component';
import {ProfileEditComponent} from './shared/compoments/edit-profil/edit-profil.component';
import {EmployeDemandeCongeComponent} from './features/employe/employe-demande-conge/employe-demande-conge.component';
import {RhStatsComponent} from './features/ressource-humaine/rh-stats/rh-stats.component';
import {RhDemandeCongeComponent} from './features/ressource-humaine/rh-demande-conge/rh-demande-conge.component';
import {RhTypeCongeComponent} from './features/ressource-humaine/rh-type-conge/rh-type-conge.component';
import { GestionEquipesComponent} from './features/ressource-humaine/rh-gestion-equipe/rh-gestion-equipe.component';
import {ManagerStatsComponent} from './features/manager/manager-stats/manager-stats.component';
import {ManagerDemandeCongeComponent} from './features/manager/manager-demande-conge/manager-demande-conge.component';
import {ManagerEquipeComponent} from './features/manager/manager-equipe/manager-equipe.component';
import {
  ManagerGestionEquipeComponent
} from './features/manager/manager-gestion-equipe/manager-gestion-equipe.component';
import {RhSupervisionComponent} from './features/ressource-humaine/rh-supervision/rh-supervision.component';
import {RhRapportComponent} from './features/ressource-humaine/rh-rapport/rh-rapport.component';
import {RhStatsCongeComponent} from './features/ressource-humaine/rh-stats-conge/rh-stats-conge.component';

export const routes: Routes = [
  //Si l'URL est vide '
  { path: '', redirectTo : 'login', pathMatch: 'full' },

  // Ondefinit la route pour le composant Login
  { path: 'login', component: LoginComponent },

  // Ondefinit la route pour le composant AdminDash
  {
    path: 'admin-dash',
    component: AdminDashComponent,
    children: [
      { path: 'dashboard', component: StatsComponent }, // Par défaut on voit les stats
      { path: 'gerer-employes', component: GererEmployesComponent },
      { path: 'gerer-postes', component: GererPostesComponent },
      { path: 'journal-audit', component: JournalAuditComponent },
      { path: 'regle-configuration', component: RegleConfigurationComponent },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  },

  // Routes pour les autres dashboards
  { path: 'manager-dash',
    component: ManagerDashComponent,
    children: [
      { path: 'dashboard', component: ManagerStatsComponent },
      { path: 'demandeCongesMn', component: ManagerDemandeCongeComponent },
      { path: 'gestionEquipe', component: ManagerEquipeComponent },
      { path: 'dashEquipe', component: ManagerGestionEquipeComponent },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  },

  // Routes pour les autres dashboards
  {
    path: 'rh-dash',
    component: RhDashComponent,
    children: [
      { path: 'dashboard', component: RhStatsComponent },
      { path: 'demandeConges', component: RhDemandeCongeComponent },
      { path: 'typesConge', component: RhTypeCongeComponent },
      { path: 'gestionEquipes', component: GestionEquipesComponent },
      { path: 'supervisionAlertes', component: RhSupervisionComponent},
      { path: 'rapportRh', component: RhRapportComponent},
      { path: 'statsConges', component: RhStatsCongeComponent},
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
    ]
  },

  // Routes pour les autres dashboards
  {
    path: 'employe-dash',
    component: EmployeDashComponent,
    children: [
      { path: 'dashboard', component: EmployeStatsComponent },
      { path: 'pointage', component: EmployePointageComponent },
      { path: 'profil', component: ProfileEditComponent },
      { path: 'demandeConge', component: EmployeDemandeCongeComponent},
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  }
];
