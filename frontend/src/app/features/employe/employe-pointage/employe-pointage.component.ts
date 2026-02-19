import { Component, OnInit } from '@angular/core';
import { PointageService } from '../../../core/services/pointage/pointage.service';
import { AuthService } from '../../../core/services/auth.service';
import { DatePipe, DecimalPipe, NgClass, NgIf, NgFor } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-employe-pointage',
  standalone: true,
  templateUrl: './employe-pointage.component.html',
  styleUrls: ['./employe-pointage.component.css'],
  imports: [NgFor, NgClass, DecimalPipe, DatePipe, FormsModule, NgIf]
})
export class EmployePointageComponent implements OnInit {

  // Données de pointage
  pointagesAffiches: any[] = [];
  pointagesAujourdhui: any[] = [];

  // État de l'interface
  idConnecte!: number;
  dateFiltre: string = '';
  regles: any = {};
  message: { text: string, type: string } | null = null;

  // Statistiques
  totalHeuresJour: number = 0;
  heuresSup: number = 0;
  alerteDuJour: any = null;

  // Pagination
  currentPage: number = 1;
  itemsPerPage: number = 10;

  constructor(
    private pointageService: PointageService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.recupererUtilisateurLogge();
    this.chargerReglesEtPointages();
  }

  // --- CHARGEMENT DES DONNÉES ---

  chargerReglesEtPointages(): void {
    // 1. Charger les règles (pauses, seuils, etc.)
    this.pointageService.getRegles().subscribe(r => this.regles = r);

    // 2. Charger les pointages d'aujourd'hui (pour bloquer les boutons déjà cliqués)
    this.pointageService.getMonHistorique(this.idConnecte, this.aujourdhui()).subscribe(data => {
      this.pointagesAujourdhui = data;
    });

    // 3. Charger la situation officielle du Back-end (Alerte Retard ou Absence)
    this.pointageService.getMaSituationActuelle(this.idConnecte).subscribe(alerte => {
      this.alerteDuJour = alerte;
    });
  }

  recupererUtilisateurLogge(): void {
    const id = this.authService.getEmployeId();
    if (id) {
      this.idConnecte = id;
      this.initialiserSurAujourdhui();
    } else {
      this.afficherAlerte("Session invalide, veuillez vous reconnecter", "danger");
    }
  }

  // --- LOGIQUE DE VÉRIFICATION (STATUTS) ---

  estDejaPointe(type: string): boolean {
    return this.pointagesAujourdhui.some(p => p.typePointage === type);
  }

// Dans employe-pointage.component.ts

  estEnRetard(): boolean {
    // SI ON A DÉJÀ POINTÉ L'ENTRÉE, ON N'AFFICHE PLUS L'ALERTE RETARD
    if (this.estDejaPointe('ENTREE')) return false;

    // 1. Priorité à l'alerte officielle du Back
    if (this.alerteDuJour?.type === 'RETARD') return true;

    // 2. Calcul de secours si pas encore d'alerte en base
    if (!this.regles.seuilRetard || !this.regles.seuilAbsence) return false;

    const maintenant = this.maintenantHeure();
    return maintenant > this.regles.seuilRetard && maintenant <= this.regles.seuilAbsence;
  }

  estAbsent(): boolean {
    // SI ON A DÉJÀ POINTÉ L'ENTRÉE, ON N'AFFICHE PLUS L'ALERTE ABSENCE
    if (this.estDejaPointe('ENTREE')) return false;

    // 1. Priorité à l'alerte officielle du Back
    if (this.alerteDuJour?.type === 'ABSENCE_NON_JUSTIFIEE') return true;

    // 2. Calcul de secours
    if (!this.regles.seuilAbsence) return false;

    const maintenant = this.maintenantHeure();
    return maintenant > this.regles.seuilAbsence;
  }

  // estAbsent(): boolean {
  //   if (this.estDejaPointe('ENTREE')) return false;
  //
  //   const maintenant = this.maintenantHeure();
  //
  //   // N'afficher l'alerte du back QUE si l'heure actuelle dépasse effectivement le seuil
  //   if (this.alerteDuJour?.type === 'ABSENCE_NON_JUSTIFIEE' && maintenant > this.regles.seuilAbsence) {
  //     return true;
  //   }
  //
  //   if (!this.regles.seuilAbsence) return false;
  //   return maintenant > this.regles.seuilAbsence;
  // }

  private maintenantHeure(): string {
    return new Date().toLocaleTimeString('fr-FR', { hour12: false, hour: '2-digit', minute: '2-digit' });
  }

  aujourdhui(): string {
    return new Date().toISOString().split('T')[0];
  }

  // --- ACTIONS ET FILTRES ---

  initialiserSurAujourdhui(): void {
    this.dateFiltre = this.aujourdhui();
    this.filtrerParDate();
  }

  filtrerParDate(): void {
    if (!this.dateFiltre) {
      this.chargerTout();
      return;
    }
    this.pointageService.getMonHistorique(this.idConnecte, this.dateFiltre).subscribe({
      next: (data) => {
        this.pointagesAffiches = data;
        this.currentPage = 1; // RESET ICI
        this.calculerHeuresDuJour();
      }
    });
  }

  chargerTout(): void {
    this.dateFiltre = ''; // On vide le champ date
    this.pointageService.getMonHistorique(this.idConnecte).subscribe({
      next: (data) => {
        this.pointagesAffiches = data;
        this.calculerHeuresDuJour(); // Sera mis à 0 grâce à la modif ci-dessus
      },
      error: (err) => console.error('Erreur historique complet', err)
    });
  }

  fairePointer(type: string): void {
    if (this.estDejaPointe(type)) {
      this.afficherAlerte(`Action ${type} déjà validée aujourd'hui.`, 'warning');
      return;
    }

    // Ajout de la boîte de dialogue de confirmation
    const messageConfirmation = `Êtes-vous sûr de vouloir enregistrer votre ${type.replace('_', ' ').toLowerCase()} ?`;

    if (confirm(messageConfirmation)) {
      this.pointageService.effectuerPointage(this.idConnecte, type).subscribe({
        next: () => {
          this.afficherAlerte(`Pointage ${type} enregistré avec succès !`, 'success');
          this.chargerReglesEtPointages(); // Rafraîchit les états des boutons
          this.filtrerParDate(); // Rafraîchit le tableau
        },
        error: (err) => {
          const messageErreur = err.error?.message || 'Erreur lors du pointage';
          this.afficherAlerte(messageErreur, 'danger');
        }
      });
    } else {
      // Optionnel : un petit message si l'utilisateur annule
      console.log('Pointage annulé par l\'utilisateur');
    }
  }

  // --- CALCULS ET UI ---

  calculerHeuresDuJour(): void {
    if (!this.dateFiltre) {
      this.totalHeuresJour = 0;
      this.heuresSup = 0;
      return;
    }

    // 1. Durée totale de travail (envoyée par le Back lors de la SORTIE)
    // On cherche le pointage de SORTIE du jour filtré
    const pointageSortie = this.pointagesAffiches.find(p =>
      p.typePointage === 'SORTIE' && p.heurePointage.startsWith(this.dateFiltre)
    );

    if (pointageSortie) {
      this.totalHeuresJour = pointageSortie.dureeTotale || 0;

      // 2. Récupération des Heures Sup calculées par le Backend
      // Si tu as ajouté le champ heuresSupplementaires dans l'entité :
      this.heuresSup = pointageSortie.heuresSupplementaires || 0;

      // SINON (calcul de secours si pas de champ dédié) :
      // const limite = parseFloat(this.regles.dureeStandard || '8');
      // this.heuresSup = this.totalHeuresJour > limite ? this.totalHeuresJour - limite : 0;
    } else {
      this.totalHeuresJour = 0;
      this.heuresSup = 0;
    }
  }

  afficherAlerte(msg: string, type: string): void {
    this.message = { text: msg, type: type };
    setTimeout(() => this.message = null, 4000);
  }

  isPauseDisponible(): boolean {
    if (!this.regles.pauseDebutAutorise || !this.regles.pauseFinAutorise) return true;

    const maintenant = new Date();
    const heure = maintenant.getHours().toString().padStart(2, '0') + ":" +
      maintenant.getMinutes().toString().padStart(2, '0');

    return heure >= this.regles.pauseDebutAutorise && heure <= this.regles.pauseFinAutorise;
  }

  formaterDuree(heuresDecimales: number | undefined | null): string {
    if (heuresDecimales === undefined || heuresDecimales === null || heuresDecimales <= 0) {
      return '--';
    }

    const h = Math.floor(heuresDecimales);
    const m = Math.round((heuresDecimales - h) * 60);

    if (h === 0) {
      return `${m}min`;
    } else if (m === 0) {
      return `${h}h`;
    } else {
      return `${h}h ${m}min`;
    }
  }

  // 1. Découpage dynamique de la liste filtrée
  get pointagesPagines() {
    const startIndex = (this.currentPage - 1) * this.itemsPerPage;
    return this.pointagesAffiches.slice(startIndex, startIndex + this.itemsPerPage);
  }

  // 2. Calcul du nombre total de pages
  get totalPages(): number {
    return Math.ceil(this.pointagesAffiches.length / this.itemsPerPage);
  }

  // 3. Méthode de navigation
  goToPage(page: number): void {
    if (page >= 1 && page <= this.totalPages) {
      this.currentPage = page;
    }
  }
}
