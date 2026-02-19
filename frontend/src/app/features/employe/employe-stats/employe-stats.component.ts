import { Component, OnInit, ViewChild, ElementRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Chart, registerables } from 'chart.js';
import { StatsService } from '../../../core/services/stats/stats.service';
import { AuthService } from '../../../core/services/auth.service';
import { PointageService } from '../../../core/services/pointage/pointage.service';

Chart.register(...registerables);

@Component({
  selector: 'app-employe-stats',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './employe-stats.component.html',
  styleUrl: './employe-stats.component.css'
})
export class EmployeStatsComponent implements OnInit {
  stats: any;
  pointagesAujourdhui: any[] = [];
  idConnecte: number | null = null;
  myBarChart: any;

  @ViewChild('barChart') barChartCanvas!: ElementRef;

  constructor(
    private statsService: StatsService,
    private authService: AuthService,
    private pointageService: PointageService
  ) {}

  ngOnInit() {
    this.idConnecte = this.authService.getEmployeId();
    if (this.idConnecte) {
      this.chargerDonnees();
    }
  }

  chargerDonnees() {
    // 1. Récupère les stats calculées (Solde, Heures réelles, Seuils)
    this.statsService.getEmployeSummary(this.idConnecte!).subscribe({
      next: (data) => {
        this.stats = data;
        setTimeout(() => this.initChart(), 0);
      },
      error: (err) => console.error("Erreur stats:", err)
    });

    // 2. Récupère les pointages réels du jour pour les alertes
    const hoy = new Date().toISOString().split('T')[0];
    this.pointageService.getMonHistorique(this.idConnecte!, hoy).subscribe(data => {
      this.pointagesAujourdhui = data;
    });
  }

  initChart() {
    if (this.myBarChart) this.myBarChart.destroy();

    const labels = Object.keys(this.stats.heuresParJour);
    const values = Object.values(this.stats.heuresParJour);

    this.myBarChart = new Chart(this.barChartCanvas.nativeElement, {
      type: 'bar',
      data: {
        // Formate la date en jour de la semaine (Lun, Mar...)
        labels: labels.map(l => new Date(l).toLocaleDateString('fr-FR', { weekday: 'short' })),
        datasets: [{
          label: 'Heures travaillées',
          data: values,
          backgroundColor: '#3498db',
          borderRadius: 6
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        scales: { y: { beginAtZero: true, max: 12 } }
      }
    });
  }

  estDejaPointe(type: string): boolean {
    return this.pointagesAujourdhui.some(p => p.typePointage === type);
  }

  estEnRetard(): boolean {
    if (this.estDejaPointe('ENTREE') || !this.stats?.seuilRetard || !this.stats?.seuilAbsence) return false;
    const maintenant = new Date().toLocaleTimeString('fr-FR', { hour12: false, hour: '2-digit', minute: '2-digit' });

    // RETARD = Après le seuil de retard MAIS AVANT l'absence
    return maintenant > this.stats.seuilRetard && maintenant <= this.stats.seuilAbsence;
  }

  estAbsent(): boolean {
    if (this.estDejaPointe('ENTREE') || !this.stats?.seuilAbsence) return false;
    const maintenant = new Date().toLocaleTimeString('fr-FR', { hour12: false, hour: '2-digit', minute: '2-digit' });

    // ABSENT = Strictement après le seuil d'absence
    return maintenant > this.stats.seuilAbsence;
  }
}
