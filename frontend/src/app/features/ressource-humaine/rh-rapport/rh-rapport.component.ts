import { Component } from '@angular/core';
import { RapportService } from '../../../core/services/rapport/rapport.service';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-rh-rapport',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './rh-rapport.component.html',
  styleUrls: ['./rh-rapport.component.css']
})
export class RhRapportComponent {
  dateDebut: string = '';
  dateFin: string = '';
  isDownloading: boolean = false;

  constructor(private rapportService: RapportService) {}

  onDownload(format: string) {
    if (!this.dateDebut || !this.dateFin) {
      alert("Veuillez sélectionner une période complète.");
      return;
    }

    this.isDownloading = true;

    this.rapportService.exporterRapport(this.dateDebut, this.dateFin, format).subscribe({
      next: (blob) => {
        this.traiterBlob(blob, format);
        this.isDownloading = false;
      },
      error: (err) => {
        // On vérifie si c'est une erreur "fantôme" (type IDM ou interception)
        // Si le statut est 0 ou 204 (comme dans tes logs), on ne bloque pas l'utilisateur
        if (err.status === 0 || err.status === 204) {
          console.warn("Téléchargement géré par une extension externe.");
        } else {
          alert("Erreur lors de la génération du rapport.");
        }
        this.isDownloading = false;
      }
    });
  }

  private traiterBlob(blob: Blob, format: string) {
    const ext = format === 'pdf' ? 'pdf' : 'xlsx';
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `rapport_paie_${this.dateDebut}_au_${this.dateFin}.${ext}`;
    link.click();
    window.URL.revokeObjectURL(url);
  }
}
