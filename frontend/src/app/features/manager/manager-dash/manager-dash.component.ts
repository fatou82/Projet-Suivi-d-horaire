import { Component } from '@angular/core';
import { NgIf } from '@angular/common';
import { ProfileEditComponent } from '../../../shared/compoments/edit-profil/edit-profil.component';
import { AuthService } from '../../../core/services/auth.service';
import { RouterOutlet, RouterLink, RouterLinkActive, Router } from '@angular/router';

@Component({
  selector: 'app-manager-dash',
  standalone: true,
  imports: [NgIf, ProfileEditComponent, RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './manager-dash.component.html',
  styleUrl: './manager-dash.component.css' // Réutilise le CSS global des layouts
})
export class ManagerDashComponent {
  isSidebarCollapsed = false;
  isProfileOpen = false;
  activeTab: 'infos' | 'password' = 'infos';

  constructor(private authService: AuthService, private router: Router) {}

  // Vérifie si le manager a aussi le rôle employé
  canSwitchView(): boolean {
    const roles = this.authService.getUserRoles();
    return roles.length > 1;
  }

  // Redirection vers l'espace perso
  switchToEmployeeView() {
    this.router.navigate(['/employe-dash']);
  }

  toggleSidebar() { this.isSidebarCollapsed = !this.isSidebarCollapsed; }

  toggleProfileModal(mode: 'infos' | 'password') {
    this.activeTab = mode;
    this.isProfileOpen = !this.isProfileOpen;
  }

  logout() {
    if(confirm('Déconnexion de l\'espace Manager ?')) {
      localStorage.clear();
      window.location.href = '/login';
    }
  }
}
