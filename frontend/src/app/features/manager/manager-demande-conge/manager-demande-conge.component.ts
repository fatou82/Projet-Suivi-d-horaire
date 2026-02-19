import {Component, OnInit} from '@angular/core';
import {ManagerService} from '../../../core/services/demandeConge/manager.service';
import { AuthService } from '../../../core/services/auth.service';
import {DatePipe, NgClass, NgForOf, NgIf} from '@angular/common';
import {FormsModule} from '@angular/forms';

@Component({
  selector: 'app-manager-demande-conge',
  imports: [
    NgClass,
    NgIf,
    DatePipe,
    NgForOf,
    FormsModule
  ],
  templateUrl: './manager-demande-conge.component.html',
  styleUrl: './manager-demande-conge.component.css'
})

export class ManagerDemandeCongeComponent implements OnInit {
  demandes: any[] = [];
  filteredDemandes: any[] = [];
  allFilteredDemandes: any[] = [];
  searchTerm: string = '';
  filterStatus: string = 'TOUT';
  managerId: number | null = null;
  currentPage: number = 1;
  itemsPerPage: number = 10;
  totalPages: number = 0;

  constructor(
    private managerService: ManagerService,
    private authService: AuthService
    ) {}

  ngOnInit(): void {
    this.managerId = this.authService.getEmployeId();

    if (this.managerId) {
      this.chargerDemandes();
    } else {
      console.error("Impossible de récupérer l'ID du manager depuis le token. Vérifiez la connexion.");
    }
  }

  chargerDemandes() {
    if (this.managerId) {
      this.managerService.getDemandesEquipe(this.managerId).subscribe({
        next: (data) => {
          this.demandes = data;
          this.applyFilters();
        },
        error: (err) => console.error("Erreur lors du chargement des demandes", err)
      });
    }
  }

  applyFilters() {
    const term = this.searchTerm.toLowerCase();

    // 1. Filtrage global
    this.allFilteredDemandes = this.demandes.filter(d => {
      const matchStatus = this.filterStatus === 'TOUT' || d.statut === this.filterStatus;
      const matchSearch = d.employeNomComplet.toLowerCase().includes(term);
      return matchStatus && matchSearch;
    });

    // 2. Calcul DYNAMIQUE du nombre de pages
    // Si tu as 11 demandes et itemsPerPage = 10, totalPages sera 2.
    // Si tu as 5 demandes, totalPages sera 1.
    this.totalPages = Math.ceil(this.allFilteredDemandes.length / this.itemsPerPage);

    // 3. Reset à la page 1 lors d'une recherche
    this.currentPage = 1;

    // 4. Découpage pour l'affichage
    this.updatePaginatedList();
  }

  updatePaginatedList() {
    const startIndex = (this.currentPage - 1) * this.itemsPerPage;
    const endIndex = startIndex + this.itemsPerPage;

    // On ne prend que les 10 lignes de la page actuelle
    this.filteredDemandes = this.allFilteredDemandes.slice(startIndex, endIndex);
  }

  goToPage(page: number) {
    if (page >= 1 && page <= this.totalPages) {
      this.currentPage = page;
      this.updatePaginatedList();
    }
  }


  setFilter(status: string) {
    this.filterStatus = status;
    this.applyFilters();
  }

  approuver(id: number) {
    if(confirm("Donner votre avis favorable pour cette demande ?")) {
      this.managerService.validerDemande(id).subscribe(() => this.chargerDemandes());
    }
  }

  refuser(id: number) {
    if(confirm("Refuser cette demande ?")) {
      this.managerService.refuserDemande(id).subscribe(() => this.chargerDemandes());
    }
  }
}
