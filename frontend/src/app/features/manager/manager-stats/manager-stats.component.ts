import { Component, OnInit, ViewChild, ElementRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Chart, registerables } from 'chart.js';
import { StatsService } from '../../../core/services/stats/stats.service';
import {AuthService} from '../../../core/services/auth.service';

Chart.register(...registerables);

@Component({
  selector: 'app-manager-stats',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './manager-stats.component.html',
  styleUrl: './manager-stats.component.css'
})
export class ManagerStatsComponent implements OnInit {
  stats: any;
  managerId: number | null = null;
  myPieChart: any;
  myLineChart: any;

  @ViewChild('pieChart') pieChartCanvas!: ElementRef;
  @ViewChild('lineChart') lineChartCanvas!: ElementRef;

  constructor(private statsService: StatsService, private authService: AuthService) {
    this.managerId = this.authService.getEmployeId();
  }

  ngOnInit() {
    if (this.managerId) {
      this.chargerStats();
    }
  }

  chargerStats(debut?: string, fin?: string) {
    if (!this.managerId) return;

    this.statsService.getManagerSummary(this.managerId, debut, fin).subscribe({
      next: (data) => {
        this.stats = data;
        // Petit délai pour s'assurer que le DOM est prêt
        setTimeout(() => this.initCharts(), 0);
      },
      error: (err) => console.error("Erreur Backend :", err)
    });
  }

  initCharts() {
    if (this.myPieChart) this.myPieChart.destroy();
    if (this.myLineChart) this.myLineChart.destroy();

    // --- 1. PIE CHART (Alertes) ---
    const alertLabels = Object.keys(this.stats?.alertesParType || {});
    const alertValues = Object.values(this.stats?.alertesParType || {});

    this.myPieChart = new Chart(this.pieChartCanvas.nativeElement, {
      type: 'pie',
      data: {
        labels: alertLabels.length ? alertLabels : ['Aucune alerte'],
        datasets: [{
          data: alertValues.length ? alertValues : [1],
          backgroundColor: ['#e74c3c', '#f1c40f', '#3498db', '#95a5a6']
        }]
      },
      options: { responsive: true, maintainAspectRatio: false }
    });

    // --- 2. LINE CHART (Évolution de la présence) ---
    const presenceLabels = Object.keys(this.stats?.evolutionPresence || {});
    const presenceValues = Object.values(this.stats?.evolutionPresence || {});

    this.myLineChart = new Chart(this.lineChartCanvas.nativeElement, {
      type: 'line',
      data: {
        labels: presenceLabels,
        datasets: [{
          label: 'Membres présents',
          data: presenceValues,
          borderColor: '#3498db',
          backgroundColor: 'rgba(52, 152, 219, 0.1)',
          fill: true,
          tension: 0.3, // Rend la ligne courbe
          pointRadius: 4
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        scales: {
          y: {
            beginAtZero: true,
            max: this.stats?.totalEquipe || 10,
            ticks: { stepSize: 1 }
          }
        }
      }
    });
  }
}
