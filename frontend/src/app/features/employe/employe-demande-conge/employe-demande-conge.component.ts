import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DemandeCongeService } from '../../../core/services/demandeConge/demande-conge.service';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-employe-demande-conge',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './employe-demande-conge.component.html',
  styleUrl: './employe-demande-conge.component.css'
})
export class EmployeDemandeCongeComponent implements OnInit {
  demandes: any[] = []; // Liste initialement vide
  typesConges: any[] = []; // Pour remplir le select dynamiquement
  showForm = false;
  idConnecte!: number;
  isEditMode = false;
  demandeIdEnCours: number | null = null;
  currentPage = 1;
  itemsPerPage = 10;

  nouvelleDemande = { typeCongeId: null, dateDebut: '', dateFin: '', motif: '' };

  constructor(private congeService: DemandeCongeService, private authService: AuthService) {}

  ngOnInit(): void {
    this.idConnecte = this.authService.getEmployeId()!;
    this.chargerHistorique();
    this.chargerTypesConges();
  }

  chargerHistorique() {
    this.congeService.getMesDemandes(this.idConnecte).subscribe({
      next: (data) => {
        this.demandes = data;
        this.currentPage = 1; // Retour en page 1 après une nouvelle action
      },
      error: (err) => console.error('Erreur:', err)
    });
  }

  // Récupérer les types pour le formulaire (Mariage, Maladie, etc.)
  chargerTypesConges() {
    this.congeService.getAllTypes().subscribe({
      next: (data) => {
        this.typesConges = data;
        },
      error: (err) => console.error("Impossible de charger les types", err)
    });
  }

  preparerModification(demande: any) {
    this.isEditMode = true;
    this.demandeIdEnCours = demande.id;

    // On remplit le formulaire avec les données existantes
    this.nouvelleDemande = {
      typeCongeId: demande.typeConge.id,
      dateDebut: demande.dateDebut,
      dateFin: demande.dateFin,
      motif: demande.motif
    };
    this.showForm = true;
  }

  soumettreDemande() {
    const payload = { ...this.nouvelleDemande, employeId: this.idConnecte };

    const getErrorMessage = (err: any) => {
      // Spring Boot renvoie souvent le message dans err.error.message ou directement dans err.error
      if (typeof err.error === 'string') return err.error;
      if (err.error && err.error.message) return err.error.message;
      return "Une erreur inattendue est survenue.";
    };

    if (this.isEditMode && this.demandeIdEnCours) {
      // MODE MODIFICATION
      this.congeService.modifierDemande(this.demandeIdEnCours, payload).subscribe({
        next: () => {
          alert("Demande modifiée avec succès !");
          this.finaliserAction();
        },
        error: (err) => alert(getErrorMessage(err))
      });
    } else {
      // MODE CRÉATION (votre code existant)
      this.congeService.creerDemande(payload).subscribe({
        next: () => {
          this.finaliserAction();
        },
        error: (err) => alert(getErrorMessage(err))
      });
    }

  }

  // Helper pour nettoyer après succès
  finaliserAction() {
    this.showForm = false;
    this.isEditMode = false;
    this.demandeIdEnCours = null;
    this.chargerHistorique();
    this.resetForm();
  }

  resetForm() {
    this.nouvelleDemande = { typeCongeId: null, dateDebut: '', dateFin: '', motif: '' };
  }
  annulerSaisie() {
    this.showForm = false;
    this.isEditMode = false;
    this.demandeIdEnCours = null;
    this.resetForm();
  }

  // 1. Découpage dynamique de la liste pour la page actuelle
  get demandesPaginees() {
    const startIndex = (this.currentPage - 1) * this.itemsPerPage;
    return this.demandes.slice(startIndex, startIndex + this.itemsPerPage);
  }

  // 2. Calcul du nombre de pages
  get totalPages(): number {
    return Math.ceil(this.demandes.length / this.itemsPerPage);
  }

  // 3. Navigation
  goToPage(page: number): void {
    if (page >= 1 && page <= this.totalPages) {
      this.currentPage = page;
    }
  }
}
