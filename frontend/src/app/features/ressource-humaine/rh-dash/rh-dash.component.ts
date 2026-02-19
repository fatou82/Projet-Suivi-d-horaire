import { Component } from '@angular/core';
import { NgIf } from '@angular/common';
import { ProfileEditComponent } from '../../../shared/compoments/edit-profil/edit-profil.component';
import { AuthService } from '../../../core/services/auth.service';
import { RouterOutlet, RouterLink, RouterLinkActive, Router } from '@angular/router';

@Component({
  selector: 'app-rh-dash',
  standalone: true,
  imports: [
    NgIf,
    ProfileEditComponent,
    RouterOutlet,
    RouterLink,
    RouterLinkActive
  ],
  templateUrl: './rh-dash.component.html',
  styleUrl: './rh-dash.component.css' // Utilise le même CSS que l'admin pour la cohérence
})
export class RhDashComponent {
  isSidebarCollapsed = false;
  isProfileOpen = false;
  activeTab: 'infos' | 'password' = 'infos';

  constructor(private authService: AuthService, private router: Router) {}

  // Vérifie si l'utilisateur a plusieurs rôles (ex: RH + EMPLOYE)
  canSwitchView(): boolean {
    const roles = this.authService.getUserRoles();
    return roles.length > 1;
  }

  // Redirection vers le dashboard employé
  switchToEmployeeView() {
    this.router.navigate(['/employe-dash']); // Vérifie bien que c'est le bon chemin dans ton app-routing
  }

  toggleSidebar() {
    this.isSidebarCollapsed = !this.isSidebarCollapsed;
  }

  toggleProfileModal(mode: 'infos' | 'password') {
    this.activeTab = mode;
    this.isProfileOpen = !this.isProfileOpen;
  }

  logout() {
    if(confirm('Déconnexion de l\'espace RH ?')) {
      localStorage.clear();
      window.location.href = '/login';
    }
  }
}
