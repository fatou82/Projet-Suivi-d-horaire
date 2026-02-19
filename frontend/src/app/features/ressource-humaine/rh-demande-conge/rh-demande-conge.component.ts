import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DemandeCongeService } from '../../../core/services/demandeConge/demande-conge.service';

@Component({
  selector: 'app-rh-demande-conge',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './rh-demande-conge.component.html',
  styleUrl: './rh-demande-conge.component.css'
})
export class RhDemandeCongeComponent implements OnInit {
  demandes: any[] = [];
  filteredDemandes: any[] = [];
  searchTerm: string = '';
  filterStatus: string = 'TOUT';

  // --- NOUVELLES VARIABLES POUR LA SAISIE RH ---
  showSaisieModal: boolean = false;
  employes: any[] = [];
  typesConge: any[] = [];
  saisieRH = {
    employeId: null,
    typeCongeId: null,
    dateDebut: '',
    dateFin: '',
    motif: ''
  };

  currentPage: number = 1;
  itemsPerPage: number = 10;

  constructor(private demandeService: DemandeCongeService) {}

  ngOnInit(): void {
    this.chargerDemandes();
    // On charge les types une fois pour toutes pour la modal
    this.demandeService.getAllTypes().subscribe(data => this.typesConge = data);
  }

  // --- NOUVELLES MÉTHODES POUR LA SAISIE RH ---
  openSaisieModal() {
    this.showSaisieModal = true;
    if (this.employes.length === 0) {
      this.demandeService.getListeEmployes().subscribe(data => this.employes = data);
    }
  }

  closeSaisieModal() {
    this.showSaisieModal = false;
    this.resetSaisieForm();
  }

  resetSaisieForm() {
    this.saisieRH = { employeId: null, typeCongeId: null, dateDebut: '', dateFin: '', motif: '' };
  }

  validerSaisieDirecte() {
    if (!this.saisieRH.employeId || !this.saisieRH.typeCongeId || !this.saisieRH.dateDebut || !this.saisieRH.dateFin) {
      alert("Veuillez remplir tous les champs obligatoires.");
      return;
    }

    this.demandeService.saisirCongeRH(this.saisieRH).subscribe({
      next: () => {
        alert("Congé enregistré et validé avec succès !");
        this.closeSaisieModal();
        this.chargerDemandes(); // Rafraîchit le tableau principal
      },
      error: (err) => alert("Erreur : " + (err.error?.error || "Serveur injoignable"))
    });
  }

  // --- TES ANCIENNES FONCTIONS (NON TOUCHÉES) ---
  chargerDemandes() {
    this.demandeService.getToutesLesDemandes().subscribe(data => {
      this.demandes = data;
      this.applyFilters();
    });
  }

  setFilter(status: string) {
    this.filterStatus = status;
    this.applyFilters();
  }

  applyFilters() {
    const term = this.searchTerm.toLowerCase().trim();
    this.filteredDemandes = this.demandes.filter(d => {
      const matchStatus = this.filterStatus === 'TOUT' || d.statut === this.filterStatus;
      const nom = d.demandeur?.nom?.toLowerCase() || '';
      const prenom = d.demandeur?.prenom?.toLowerCase() || '';
      const type = d.typeConge?.nom?.toLowerCase() || '';
      const matchSearch = nom.includes(term) || prenom.includes(term) || type.includes(term);
      return matchStatus && matchSearch;
    });
    this.currentPage = 1;
  }

  validerDemande(id: number) {
    if (confirm("Confirmer la validation finale par la RH ? (Le solde sera déduit)")) {
      this.demandeService.validerDefinitivement(id).subscribe({
        next: () => {
          alert("Demande validée et solde mis à jour !");
          this.chargerDemandes();
        },
        error: (err) => alert("Erreur: " + err.error)
      });
    }
  }

  rejeterDemande(id: number) {
    if (confirm("Voulez-vous rejeter cette demande ?")) {
      this.demandeService.refuserDemande(id).subscribe({
        next: () => {
          alert("Demande refusée.");
          this.chargerDemandes();
        }
      });
    }
  }

  annulerConge(id: number) {
    if (confirm("Voulez-vous vraiment annuler ce congé ? Si déjà validé, le solde de l'employé sera recrédité.")) {
      this.demandeService.annulerDemande(id).subscribe({
        next: (res) => {
          alert(res.message);
          this.chargerDemandes();
        },
        error: (err) => alert("Erreur : " + err.error)
      });
    }
  }

  isAnnulable(dateDebut: any): boolean {
    const aujourdhui = new Date();
    aujourdhui.setHours(0, 0, 0, 0);
    const debutConge = new Date(dateDebut);
    debutConge.setHours(0, 0, 0, 0);
    return debutConge > aujourdhui;
  }

  executerNettoyage(): void {
    if (confirm("Voulez-vous annuler toutes les demandes en attente dont la date de début est dépassée ?")) {
      this.demandeService.nettoyerDemandesExpirees().subscribe({
        next: (response) => {
          alert(response.message);
          this.chargerDemandes();
        },
        error: (err) => alert("Une erreur est survenue lors du nettoyage.")
      });
    }
  }

  // 1. Liste paginée pour le HTML
  get demandesPaginees() {
    const startIndex = (this.currentPage - 1) * this.itemsPerPage;
    return this.filteredDemandes.slice(startIndex, startIndex + this.itemsPerPage);
  }

  // 2. Calcul du nombre total de pages basé sur la liste déjà filtrée
  get totalPages(): number {
    return Math.ceil(this.filteredDemandes.length / this.itemsPerPage);
  }

  // 3. Navigation
  goToPage(page: number): void {
    if (page >= 1 && page <= this.totalPages) {
      this.currentPage = page;
    }
  }
}
