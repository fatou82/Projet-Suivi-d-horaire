import { Component } from '@angular/core';
import { AuthService } from '../../../core/services/auth.service';
import { Router } from '@angular/router';
import {FormsModule} from '@angular/forms';
import {CommonModule} from '@angular/common';

@Component({   selector: 'app-login',
  imports: [
    FormsModule,
    CommonModule
  ],
  standalone: true,
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {
  loginData = { email: '', motDePasse: '' };

  constructor(private authService: AuthService, private router: Router) {}

  onLogin() {
    // Validation côté client (évite l'appel API si vide)
    if (!this.loginData.email || !this.loginData.motDePasse) {
      alert('Veuillez saisir votre email et votre mot de passe.');
      return;
    }

    this.authService.login(this.loginData).subscribe({
      next: (response) => {
        this.authService.saveToken(response.token);
        this.authService.saveUserRoles(response.roles);
        this.redirectUserBasedOnRole(response.roles);
      },
      error: (err) => {
        console.error('Détails erreur:', err);

        // --- LOGIQUE DE FILTRAGE DU MESSAGE ---
        let messageAffiche = "Une erreur est survenue lors de la connexion.";

        // Si c'est une erreur de validation Spring (comme sur votre image)
        if (err.status === 400 || err.error?.message?.includes('Validation failed')) {
          messageAffiche = "Mot de passe requis.";
        }
        // Si les identifiants sont incorrects (généralement 401 ou 403)
        else if (err.status === 401 || err.status === 403) {
          messageAffiche = "Email ou mot de passe incorrect.";
        }
        // Sinon, on affiche le message du serveur s'il est simple
        else if (err.error && typeof err.error.message === 'string') {
          messageAffiche = err.error.message;
        }

        alert(messageAffiche);
      }
    });
  }

  private redirectUserBasedOnRole(roles: string[]) {
    // 1. Priorité la plus haute : Administrateur
    if (roles.includes('ROLE_ADMINISTRATEUR')) {
      this.router.navigate(['/admin-dash']);
    }
    // 2. Deuxième priorité : RH
    else if (roles.includes('ROLE_RESSOURCE_HUMAINE')) {
      this.router.navigate(['/rh-dash']);
    }
    // 3. Cas particulier : Manager (même s'il est aussi employé)
    else if (roles.includes('ROLE_MANAGER')) {
      this.router.navigate(['/manager-dash']);
    }
    // 4. Par défaut : Employé
    else {
      this.router.navigate(['/employe-dash']);
    }
  }
}
