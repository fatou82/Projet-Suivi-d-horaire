import { Component, OnInit } from '@angular/core';
import { DemandeCongeService } from '../../../core/services/demandeConge/demande-conge.service';
import { Chart, registerables } from 'chart.js';
import {FormsModule} from '@angular/forms';
import {NgForOf, NgIf} from '@angular/common';
Chart.register(...registerables);

@Component({
  selector: 'app-rh-stats-conge',
  standalone: true,
  templateUrl: './rh-stats-conge.component.html',
  imports: [
    FormsModule,
    NgForOf,
    NgIf
  ],
  styleUrls: ['./rh-stats-conge.component.css']
})
export class RhStatsCongeComponent implements OnInit {
  employes: any[] = [];
  selectedEmployeId: number | null = null;
  statsData: any[] = [];
  totalJours: number = 0;
  chart: any;
  colors = ['#3498db', '#2ecc71', '#f1c40f', '#e74c3c', '#9b59b6'];
  anneeSelectionnee: number = new Date().getFullYear();
  anneesDisponibles: number[] = [2024, 2025, 2026];

  constructor(private congeService: DemandeCongeService) {}

  ngOnInit() {
    this.congeService.getListeEmployes().subscribe(data => this.employes = data);
  }

  // Cette méthode devient l'unique point d'entrée pour les données
  // rh-stats-conge.component.ts

  chargerStats() {
    if (!this.selectedEmployeId) {
      this.statsData = [];
      this.totalJours = 0;
      if (this.chart) this.chart.destroy();
      return;
    }

    this.congeService.getStatsParId(this.selectedEmployeId, this.anneeSelectionnee).subscribe({
      next: (data) => {
        // --- CORRECTION ICI : On ne garde que les lignes où jours > 0 ---
        this.statsData = data.filter(stat => stat[1] > 0);

        if (this.statsData.length > 0) {
          this.totalJours = this.statsData.reduce((sum, item) => sum + item[1], 0);

          setTimeout(() => {
            const labels = this.statsData.map(item => item[0]);
            const values = this.statsData.map(item => item[1]);
            this.renderChart(labels, values);
          }, 0);
        } else {
          this.totalJours = 0;
          if (this.chart) this.chart.destroy();
        }
      },
      error: (err) => console.error("Erreur stats", err)
    });
  }

  // On simplifie les événements
  onEmployeChange() {
    this.chargerStats();
  }

  onAnneeChange() {
    this.chargerStats();
  }

  renderChart(labels: string[], values: number[]) {
    if (this.chart) this.chart.destroy();
    this.chart = new Chart('congeChart', {
      type: 'doughnut',
      data: {
        labels: labels,
        datasets: [{
          data: values,
          backgroundColor: this.colors,
          hoverOffset: 15
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: false } } // Masqué car on a notre propre liste
      }
    });
  }
}
