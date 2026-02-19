import {Component} from '@angular/core';
import {RouterLink, RouterLinkActive, RouterOutlet, Router} from '@angular/router';
import {ProfileEditComponent} from '../../../shared/compoments/edit-profil/edit-profil.component';
import { AuthService } from '../../../core/services/auth.service';
import {NgIf} from '@angular/common';

@Component({
  selector: 'app-employe-dash',
  standalone: true,
  imports: [
    RouterOutlet,
    ProfileEditComponent,
    NgIf,
    RouterLink,
    RouterLinkActive
  ],
  templateUrl: './employe-dash.component.html',
  styleUrl: './employe-dash.component.css'
})

export class EmployeDashComponent {
  isSidebarCollapsed = false;
  isProfileOpen = false;
  activeTab: 'infos' | 'password' = 'infos';

  constructor(private authService: AuthService, private router: Router) {}

  // Détermine vers quel dashboard retourner
  getBackRoute(): { route: string, label: string } | null {
    const roles = this.authService.getUserRoles();

    if (roles.includes('ROLE_RESSOURCE_HUMAINE')) {
      return { route: '/rh-dash/dashboard', label: 'Espace RH' };
    } else if (roles.includes('ROLE_MANAGER')) {
      return { route: '/manager-dash/dashboard', label: 'Espace Manager' };
    }

    return null; // Rien pour un simple employé
  }

  // Action de redirection
  goBackToAdmin() {
    const destination = this.getBackRoute();
    if (destination) {
      this.router.navigate([destination.route]);
    }
  }

  toggleSidebar() {
    this.isSidebarCollapsed = !this.isSidebarCollapsed;
  }

  toggleProfileModal(mode: 'infos' | 'password') {
    this.activeTab = mode;
    this.isProfileOpen = !this.isProfileOpen;
  }

  logout() {
    if(confirm('Voulez-vous vraiment vous déconnecter de votre espace personnel ?')) {
      localStorage.clear();
      window.location.href = '/login';
    }
  }
}
