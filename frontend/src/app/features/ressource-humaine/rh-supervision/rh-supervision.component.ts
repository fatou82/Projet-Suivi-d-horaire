import { Component, OnInit } from '@angular/core';
import { AlerteService } from '../../../core/services/alerte/alerte.service';
import { EmployeService } from '../../../core/services/employe/employe.service';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-rh-supervision',
  standalone: true,
  imports: [CommonModule, FormsModule, DatePipe],
  templateUrl: './rh-supervision.component.html',
  styleUrls: ['./rh-supervision.component.css'] // Utilise le même CSS que manager
})
export class RhSupervisionComponent implements OnInit {
  alertes: any[] = [];
  employeSelectionneId: number | null = null;
  listeEmployes: any[] = [];

  // Par défaut : du 1er du mois à aujourd'hui
  dateDebut: string = '';
  dateFin: string = new Date().toISOString().split('T')[0];
  typeFiltre: string = '';

  currentPage: number = 1;
  itemsPerPage: number = 10;

  constructor(
    private alerteService: AlerteService,
    private employeService: EmployeService,
    ) {}

  ngOnInit(): void {
    const hoy = new Date().toISOString().split('T')[0];
    this.dateDebut = hoy;
    this.dateFin = hoy;
    this.chargerListeEmployes();
    this.chargerDonnees();
  }

  chargerListeEmployes(): void {
    // Utilisez le service approprié pour récupérer tous les employés (Nom/Prénom/ID)
    this.employeService.getAllEmployes().subscribe(data => {
      this.listeEmployes = data;
    });
  }

  chargerDonnees(): void {
    this.alerteService.getHistoriqueGlobalRH(
      this.dateDebut,
      this.dateFin,
      this.typeFiltre,
      this.employeSelectionneId
    ).subscribe({
      next: (data) => this.alertes = data,
      error: (err) => {
        console.error("Erreur RH alertes", err);
        alert("Erreur lors de la récupération des données. Vérifiez les filtres.");
      }
    });
  }

  filtrer(): void {
    this.currentPage = 1;
    this.chargerDonnees();
  }

  resetFiltres(): void {
    this.employeSelectionneId = null;
    this.dateDebut = '';
    this.dateFin = new Date().toISOString().split('T')[0];
    this.typeFiltre = '';
    this.chargerDonnees();
  }

  executerScan(): void {
    if(confirm("Lancer la détection des absences pour toute l'entreprise ?")) {
      this.alerteService.forcerScanRH().subscribe(() => {
        this.chargerDonnees();
      });
    }
  }

  voirUrgences(): void {
    this.alerteService.getSupervisionRH().subscribe({
      next: (data) => {
        this.alertes = data;
        // On peut vider les filtres de date pour montrer qu'on est en mode "Supervision"
        this.dateDebut = '';
        this.dateFin = '';
      },
      error: (err) => console.error("Erreur Supervision", err)
    });
  }

  arbitrerAlerte(alerte: any) {
    // 1. On récupère l'identité de l'employé
    const nomEmploye = `${alerte.employePrenom} ${alerte.employeNom}`;

    // 2. Première pop-up : Justification avec le nom
    const justification = prompt(`Justification de l'absence pour ${nomEmploye} (RH) :`);

    // Si l'utilisateur clique sur "Annuler" ou laisse vide, on arrête
    if (justification === null) return;

    if (justification.trim() !== '') {

      // 3. Deuxième pop-up : Confirmation de déduction du solde
      const estDeductible = confirm(`Voulez-vous déduire 1 jour du solde de congé de ${nomEmploye} ?`);

      // 4. Troisième pop-up : Confirmation finale de l'arbitrage
      const confirmationFinale = confirm(`Êtes-vous sûr de bien vouloir arbitrer l'absence de ${nomEmploye} ?`);

      if (confirmationFinale) {
        this.alerteService.arbitrerRH(alerte.id, justification, estDeductible).subscribe({
          next: () => {
            alert(`L'arbitrage pour ${nomEmploye} a été effectué avec succès !`);
            this.chargerDonnees();
          },
          error: (err) => {
            console.error(err);
            alert("Erreur lors de l'arbitrage : Accès refusé ou problème serveur");
          }
        });
      }
    } else {
      alert("La justification est obligatoire pour valider l'arbitrage.");
    }
  }

  // 1. Découpage automatique de la liste pour la vue
  get alertesPaginees() {
    const startIndex = (this.currentPage - 1) * this.itemsPerPage;
    return this.alertes.slice(startIndex, startIndex + this.itemsPerPage);
  }

  // 2. Calcul du nombre total de pages
  get totalPages(): number {
    return Math.ceil(this.alertes.length / this.itemsPerPage);
  }

  // 3. Navigation entre les pages
  goToPage(page: number): void {
    if (page >= 1 && page <= this.totalPages) {
      this.currentPage = page;
    }
  }
}
