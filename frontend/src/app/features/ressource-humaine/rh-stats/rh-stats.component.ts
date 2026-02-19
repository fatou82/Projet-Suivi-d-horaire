import { Component, OnInit, ViewChild, ElementRef } from '@angular/core';
import { Chart, registerables } from 'chart.js';
import { StatsService } from '../../../core/services/stats/stats.service';
import { CommonModule } from '@angular/common';

Chart.register(...registerables);

@Component({
  selector: 'app-rh-stats',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './rh-stats.component.html',
  styleUrl: './rh-stats.component.css'
})
export class RhStatsComponent implements OnInit {
  stats: any;

  // Références pour détruire les graphiques existants si besoin
  barChart: any;
  pieChart: any;

  @ViewChild('barChart') barChartCanvas!: ElementRef;
  @ViewChild('pieChart') pieChartCanvas!: ElementRef;

  constructor(private statsService: StatsService) {}

  ngOnInit() {
    this.chargerDonnees();
  }

  chargerDonnees() {
    this.statsService.getSummary().subscribe({
      next: (data) => {
        this.stats = data;
        // On laisse le temps au DOM de s'actualiser avec les @ViewChild
        setTimeout(() => this.initCharts(), 100);
      },
      error: (err) => console.error("Erreur lors de la récupération des stats", err)
    });
  }

  initCharts() {
    // --- 1. HISTOGRAMME : PAR STATUT (Ex: VALIDEE, ANNULEE) ---
    const labelsStatut = Object.keys(this.stats?.repartitionParStatut || {});
    const dataStatut = Object.values(this.stats?.repartitionParStatut || {});

    if (this.barChart) this.barChart.destroy();
    this.barChart = new Chart(this.barChartCanvas.nativeElement, {
      type: 'bar',
      data: {
        labels: labelsStatut.map(l => l.replace('_', ' ')),
        datasets: [{
          label: 'Volume par statut',
          data: dataStatut,
          backgroundColor: '#3498db',
          borderRadius: 5
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: false } }
      }
    });

    // --- 2. CAMEMBERT : PAR TYPE DE CONGÉ (Ex: Annuel, Maladie) ---
    const labelsType = Object.keys(this.stats?.repartitionParType || {});
    const dataType = Object.values(this.stats?.repartitionParType || {});

    if (this.pieChart) this.pieChart.destroy();
    this.pieChart = new Chart(this.pieChartCanvas.nativeElement, {
      type: 'pie',
      data: {
        labels: labelsType.length > 0 ? labelsType : ['Aucune donnée'],
        datasets: [{
          data: dataType.length > 0 ? dataType : [1],
          backgroundColor: ['#2ecc71', '#e74c3c', '#f1c40f', '#9b59b6', '#34495e', '#1abc9c']
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { position: 'bottom' }
        }
      }
    });
  }
}
