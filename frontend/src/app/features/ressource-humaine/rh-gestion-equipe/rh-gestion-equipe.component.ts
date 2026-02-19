import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { EquipeService } from '../../../core/services/equipe/equipe.service';

@Component({
  selector: 'app-gestion-equipes',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './rh-gestion-equipe.component.html',
  styleUrl: './rh-gestion-equipe.component.css'
})
export class GestionEquipesComponent implements OnInit {
  managers: any[] = [];
  disponibles: any[] = [];
  selectedManagerId: number | null = null;
  equipeDuManager: any[] = [];
  isCreating: boolean = false;
  managersAvecEquipe: any[] = [];
  nomEquipeSaisi: string = '';

  // Pour savoir si on est en train de modifier une équipe existante
  isEditing: boolean = false;

  constructor(private equipeService: EquipeService) {}

  ngOnInit(): void {
    this.chargerDonneesInitiales();
  }

  // Charge les données initiales : managers avec équipes, tous les managers, et employés disponibles
  chargerDonneesInitiales() {
    this.equipeService.getManagersActifs().subscribe(data => this.managersAvecEquipe = data);
    this.equipeService.getManagers().subscribe(data => this.managers = data);
    this.equipeService.getDisponibles().subscribe(data => this.disponibles = data);
  }

  // Ouvre le mode édition pour une équipe existante
  editerEquipe(manager: any) {
    this.isCreating = true;
    this.isEditing = true; // Mode modification
    this.selectedManagerId = manager.id;
    this.nomEquipeSaisi = manager.nomEquipe;
    this.onManagerChange();
  }

  saveNomEquipe() {
    if (this.selectedManagerId && this.nomEquipeSaisi) {
      this.equipeService.renommerEquipe(this.selectedManagerId, this.nomEquipeSaisi).subscribe(() => {
        this.chargerDonneesInitiales(); // Pour rafraîchir les cartes de la liste
      });
    }
  }

  // Ouvre le mode création pour une nouvelle équipe
  ouvrirCreation() {
    this.isCreating = true;
    this.isEditing = false; // Mode nouvelle équipe
    this.selectedManagerId = null;
    this.nomEquipeSaisi = '';
    this.equipeDuManager = [];
  }

  // Gère le changement de manager sélectionné
  onManagerChange() {
    if (this.selectedManagerId) {
      this.equipeService.getMembresEquipe(this.selectedManagerId).subscribe(data => {
        this.equipeDuManager = data;
      });
    }
  }

  // Ajoute un employé à l'équipe du manager sélectionné
  ajouterAEquipe(employe: any) {
    if (!this.selectedManagerId) {
      alert("Sélectionnez un responsable !");
      return;
    }

    // On envoie l'ID du manager, l'ID de l'employé ET le nom de l'équipe
    this.equipeService.ajouterMembres(this.selectedManagerId, [employe.id], this.nomEquipeSaisi)
      .subscribe(() => {
        this.chargerDonneesInitiales();
        this.onManagerChange();
      });
  }

  // Retire un employé de l'équipe du manager sélectionné
  retirerDeEquipe(employeId: number) {
    if (!this.selectedManagerId) return;
    // On passe bien le managerId et l'employeId
    this.equipeService.retirerMembre(this.selectedManagerId, employeId).subscribe(() => {
      this.chargerDonneesInitiales();
      this.onManagerChange();
    });
  }

  getSelectedManagerName(): string {
    const manager = this.managers.find(m => m.id === this.selectedManagerId);
    return manager ? `${manager.prenom} ${manager.nom}` : '';
  }
}
