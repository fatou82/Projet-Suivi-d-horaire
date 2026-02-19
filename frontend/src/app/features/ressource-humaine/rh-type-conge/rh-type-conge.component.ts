import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TypeCongeService } from '../../../core/services/typeConge/type-conge.service';

@Component({
  selector: 'app-rh-type-conge',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './rh-type-conge.component.html',
  styleUrl: './rh-type-conge.component.css'
})
export class RhTypeCongeComponent implements OnInit {
  allTypes: any[] = [];
  filteredTypes: any[] = [];
  searchTerm: string = '';
  showForm = false;
  isEditMode = false;
  currentPage: number = 1;
  itemsPerPage: number = 10;

  currentType: any = { id: null, nom: '', maxJoursParTypeConge: null };

  constructor(private typeService: TypeCongeService) {}

  ngOnInit(): void {
    this.chargerTypes();
  }

  chargerTypes() {
    this.typeService.getAll().subscribe({
      next: (data) => {
        this.allTypes = data;
        this.applyFilters();
      },
      error: (err) => console.error("Erreur lors de la récupération", err)
    });
  }

  applyFilters() {
    this.filteredTypes = this.allTypes.filter(t =>
      t.nom.toLowerCase().includes(this.searchTerm.toLowerCase())
    );
    this.currentPage = 1; // Retour à la page 1
  }

  saveType() {
    if (this.isEditMode) {
      this.typeService.update(this.currentType.id, this.currentType).subscribe({
        next: () => {
          alert("Type de congé modifié avec succès !");
          this.finaliserAction();
        },
        error: (err) => alert("Erreur lors de la modification")
      });
    } else {
      this.typeService.create(this.currentType).subscribe({
        next: () => {
          alert("Nouveau type de congé ajouté !");
          this.finaliserAction();
        },
        error: (err) => alert("Erreur lors de la création")
      });
    }
  }

  deleteType(id: number) {
    if(confirm("Êtes-vous sûr de vouloir supprimer ce type ?")) {
      this.typeService.delete(id).subscribe({
        next: () => {
          alert("Type de congé supprimé !");
          this.chargerTypes();
        },
        error: (err) => alert("Impossible de supprimer : ce type est probablement utilisé dans des demandes existantes.")
      });
    }
  }

  finaliserAction() {
    this.toggleForm();
    this.chargerTypes();
  }

  toggleForm() {
    this.showForm = !this.showForm;
    if (!this.showForm) this.resetForm();
  }

  editType(type: any) {
    this.currentType = { ...type };
    this.isEditMode = true;
    this.showForm = true;
  }

  resetForm() {
    this.currentType = { id: null, nom: '', maxJoursParTypeConge: null };
    this.isEditMode = false;
  }

  // 1. Liste découpée pour l'affichage
  get typesPagines() {
    const startIndex = (this.currentPage - 1) * this.itemsPerPage;
    return this.filteredTypes.slice(startIndex, startIndex + this.itemsPerPage);
  }

  // 2. Nombre total de pages
  get totalPages(): number {
    return Math.ceil(this.filteredTypes.length / this.itemsPerPage);
  }

  // 3. Navigation
  goToPage(page: number): void {
    if (page >= 1 && page <= this.totalPages) {
      this.currentPage = page;
    }
  }
}
