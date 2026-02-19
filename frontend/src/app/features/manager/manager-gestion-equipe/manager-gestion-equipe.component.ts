import { Component, OnInit } from '@angular/core';
import { EquipeService } from '../../../core/services/equipe/equipe.service';
import { AuthService } from '../../../core/services/auth.service';
import { NgClass, NgForOf, NgIf} from '@angular/common';
import {FormsModule} from '@angular/forms';

@Component({
  selector: 'app-mon-equipe',
  standalone: true,
  imports: [
    NgClass,
    NgForOf,
    FormsModule,
    NgIf
  ],
  templateUrl: './manager-gestion-equipe.component.html',
  styleUrls: ['./manager-gestion-equipe.component.css']
})
export class ManagerGestionEquipeComponent implements OnInit {
  membres: any[] = [];
  filterText: string = '';
  managerId: number | null = null;
  currentPage: number = 1;
  itemsPerPage: number = 10;

  constructor(
    private equipeService: EquipeService,
    private authService: AuthService) {}

  ngOnInit(): void {
    // Récupération dynamique de l'ID depuis le token
    this.managerId = this.authService.getEmployeId();

    if (this.managerId) {
      this.chargerEquipe();
    } else {
      console.error("Impossible de récupérer l'ID du manager. Vérifiez la connexion.");
    }
  }

  chargerEquipe() {
    if (this.managerId) {
      this.equipeService.getMonEquipe(this.managerId).subscribe({
        next: (data) => {
          this.membres = data;
        },
        error: (err) => {
          console.error("Erreur 500 ou autre lors du chargement de l'équipe", err);
        }
      });
    }
  }

  // 1. Liste filtrée MAIS complète (pour calculer le total des pages)
  get allFilteredMembres() {
    return this.membres.filter(m =>
      m.nomComplet.toLowerCase().includes(this.filterText.toLowerCase()) ||
      m.matricule.toLowerCase().includes(this.filterText.toLowerCase())
    );
  }

  // 2. Liste découpée pour l'affichage (Pagination)
  get membresFiltres() {
    const startIndex = (this.currentPage - 1) * this.itemsPerPage;
    return this.allFilteredMembres.slice(startIndex, startIndex + this.itemsPerPage);
  }

  // 3. Calcul dynamique du nombre de pages
  get totalPages(): number {
    return Math.ceil(this.allFilteredMembres.length / this.itemsPerPage);
  }

  goToPage(page: number) {
    if (page >= 1 && page <= this.totalPages) {
      this.currentPage = page;
    }
  }

  // Reset la page quand on recherche
  onSearchChange() {
    this.currentPage = 1;
  }

  formaterHeure(heure: string): string {
    if (!heure || heure === '--:--' || heure.length < 5) {
      return '--:--';
    }
    // On ne garde que les 5 premiers caractères (HH:mm)
    return heure.substring(0, 5);
  }
}
