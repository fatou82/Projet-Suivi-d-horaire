import { Component, OnInit, ViewChild, ElementRef } from '@angular/core';
import { Chart, registerables } from 'chart.js';
import { StatsService } from '../../../core/services/stats/stats.service';
import { CommonModule } from '@angular/common';

Chart.register(...registerables);

@Component({
  selector: 'app-stats',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './stats.component.html',
  styleUrl: './stats.component.css'
})
export class StatsComponent implements OnInit {
  // On change le nom pour être plus clair
  adminStats: any;

  @ViewChild('lineChart') lineChartCanvas!: ElementRef;
  @ViewChild('pieChart') pieChartCanvas!: ElementRef;

  constructor(private statsService: StatsService) {}

  ngOnInit() {
    this.chargerStats();
  }

  chargerStats() {
    // Appeler la nouvelle méthode Admin
    this.statsService.getAdminStats().subscribe({
      next: (data) => {
        this.adminStats = data;
        // On attend que le DOM soit rendu pour initialiser les canvas
        setTimeout(() => this.initCharts(), 0);
      },
      error: (err) => console.error("Erreur chargement stats admin:", err)
    });
  }

  initCharts() {
    if (!this.adminStats) return;

    // 1. Line Chart : Flux de présence (Dynamique)
    // On extrait les labels (jours) et les valeurs (nombre de présents)
    const fluxLabels = Object.keys(this.adminStats.fluxPresenceSemaine);
    const fluxValues = Object.values(this.adminStats.fluxPresenceSemaine);

    new Chart(this.lineChartCanvas.nativeElement, {
      type: 'line',
      data: {
        labels: fluxLabels,
        datasets: [{
          label: 'Nombre de Présents',
          data: fluxValues,
          borderColor: '#3498db',
          backgroundColor: 'rgba(52, 152, 219, 0.1)',
          fill: true,
          tension: 0.4
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        scales: { y: { beginAtZero: true } }
      }
    });

    // 2. Pie Chart : Répartition des statuts (Dynamique)
    const statutLabels = Object.keys(this.adminStats.repartitionStatuts);
    const statutValues = Object.values(this.adminStats.repartitionStatuts);

    new Chart(this.pieChartCanvas.nativeElement, {
      type: 'pie',
      data: {
        labels: statutLabels,
        datasets: [{
          data: statutValues,
          backgroundColor: ['#2ecc71', '#3498db', '#e74c3c'] // Vert, Bleu, Rouge
        }]
      },
      options: { responsive: true, maintainAspectRatio: false }
    });
  }
}
