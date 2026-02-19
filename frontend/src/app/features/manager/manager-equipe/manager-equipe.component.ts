import { Component, OnInit } from '@angular/core';
import { AlerteService } from '../../../core/services/alerte/alerte.service';
import { AuthService } from '../../../core/services/auth.service';
import {FormsModule} from '@angular/forms';
import {DatePipe, NgClass, NgForOf, NgIf} from '@angular/common';

@Component({
  selector: 'app-manager-equipe',
  templateUrl: './manager-equipe.component.html',
  imports: [
    FormsModule,
    DatePipe,
    NgClass,
    NgIf,
    NgForOf
  ],
  styleUrls: ['./manager-equipe.component.css']
})
export class ManagerEquipeComponent implements OnInit {
  alertes: any[] = [];
  dateFiltre: string = new Date().toISOString().split('T')[0];
  managerId: number | null= null;
  typeFiltre: string = '';
  allFilteredAlertes: any[] = [];
  paginatedAlertes: any[] = [];

  currentPage: number = 1;
  itemsPerPage: number = 10;

  constructor(
    private alerteService: AlerteService,
    private authService: AuthService) {}

  ngOnInit(): void {
    // Récupération dynamique de l'ID du manager connecté
    this.managerId = this.authService.getEmployeId();

    if (this.managerId) {
      this.chargerDonnees(); // Appel de la bonne méthode
    } else {
      console.error("ID Manager introuvable dans le token.");
    }
  }

  chargerDonnees(): void {
    // On vérifie que le managerId est présent avant l'appel
    if (!this.managerId) return;

    this.alerteService.getHistorique(this.managerId, this.dateFiltre, this.typeFiltre).subscribe({
      next: (data) => {
        this.alertes = data;
        console.log("Alertes chargées pour le manager : " + this.managerId);
      },
      error: (err) => console.error("Erreur chargement alertes", err)
    });
  }

  get alertesPaginees() {
    const startIndex = (this.currentPage - 1) * this.itemsPerPage;
    return this.alertes.slice(startIndex, startIndex + this.itemsPerPage);
  }

  // 2. On calcule dynamiquement le nombre total de pages
  get totalPages(): number {
    return Math.ceil(this.alertes.length / this.itemsPerPage);
  }

  goToPage(page: number): void {
    if (page >= 1 && page <= this.totalPages) {
      this.currentPage = page;
    }
  }

  // Quand on filtre, on reset toujours à la page 1
  filtrer(): void {
    this.currentPage = 1;
    this.chargerDonnees();
  }

  voirTout(): void {
    this.currentPage = 1;
    this.dateFiltre = '';
    this.typeFiltre = '';
    this.chargerDonnees();
  }

  executerScan(): void {
    if (confirm("Voulez-vous lancer le scan de présence pour votre équipe aujourd'hui ?")) {
      this.alerteService.forcerScan().subscribe({
        next: () => {
          alert("Scan effectué avec succès !");
          this.chargerDonnees();
        },
        error: (err) => console.error("Erreur lors du scan", err)
      });
    }
  }

  ouvrirArbitrage(alerte: any): void {
    // 1. On récupère le nom complet (structure : alerte.employe.prenom)
    const nomEmploye = `${alerte.employe.prenom} ${alerte.employe.nom}`;

    // 2. Justification avec le nom de l'employé
    const motif = prompt(`Justifier l'absence ou le retard de ${nomEmploye} :`);

    // Si l'utilisateur clique sur "Annuler", on sort
    if (motif === null) return;

    if (motif.trim() !== '') {

      // 3. Question sur la déduction du solde
      const deductible = confirm(`Voulez-vous déduire cette absence du solde de congé de ${nomEmploye} ?\n\n(OK = Oui / Annuler = Non, ex: Mission ou Récupération)`);

      // 4. Confirmation finale spécifique
      const confirmationFinale = confirm(`Êtes-vous sûr de bien vouloir arbitrer l'absence de ${nomEmploye} ?`);

      if (confirmationFinale) {
        this.alerteService.arbitrer(alerte.id, motif, deductible).subscribe({
          next: () => {
            // Optionnel : un petit message de succès pour confirmer
            alert(`L'arbitrage pour ${nomEmploye} a été enregistré.`);
            this.chargerDonnees();
          },
          error: (err) => {
            console.error("Erreur arbitrage manager", err);
            alert("Une erreur est survenue lors de l'enregistrement.");
          }
        });
      }
    } else {
      alert("La justification est obligatoire pour valider l'arbitrage.");
    }
  }
}
