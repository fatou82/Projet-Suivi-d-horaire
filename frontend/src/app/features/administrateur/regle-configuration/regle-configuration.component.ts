import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ConfigurationService } from '../../../core/services/configuration/configuration.service';

@Component({
  selector: 'app-configuration-admin',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './regle-configuration.component.html',
  styleUrl: './regle-configuration.component.css'
})
export class RegleConfigurationComponent implements OnInit {
  configurations: any[] = [];
  weekDays = ['LUNDI', 'MARDI', 'MERCREDI', 'JEUDI', 'VENDREDI', 'SAMEDI', 'DIMANCHE'];
  selectedHolidayDate: string = '';

  constructor(private configService: ConfigurationService) {}

  ngOnInit() {
    this.loadConfigs();
  }

  loadConfigs() {
    this.configService.getAllConfigs().subscribe(data => {
      this.configurations = data; // Contient nomCle, valeur, description, id
    });
  }

  // Permet de filtrer les configs par thématique dans le HTML
  getConfigsByGroup(identifiers: string[]): any[] {
    if (!this.configurations) return [];

    return this.configurations.filter(c => {
      // On exclut les clés qui commencent par un jour de la semaine
      const isWeekly = this.weekDays.some(day => c.nomCle.startsWith(day + '_'));
      const matchesGroup = identifiers.some(id => c.nomCle.startsWith(id) || c.nomCle === id);

      return matchesGroup && !isWeekly;
    });
  }

  // Sauvegarde toutes les configurations
  saveAllConfigs() {
    const confirmMessage = "Voulez-vous appliquer le nouveau solde de congé ( si modifiez ) à TOUS les employés actuels ? \n\n (Annuler appliquera la règle uniquement aux nouveaux)";
    const applyToAll = confirm(confirmMessage);

    // On envoie l'information au service (ajoute le paramètre boolean dans ton service Angular)
    this.configService.updateAllConfigs(this.configurations, applyToAll).subscribe({
      next: () => {
        alert("Paramètres mis à jour avec succès !");
        this.loadConfigs(); // Recharger pour être sûr
      },
      error: (err) => alert("Erreur lors de la mise à jour")
    });
  }

  getConfigByExactKey(key: string): any {
    const config = this.configurations.find(c => c.nomCle === key);
    if (config) return config;

    // Valeur par défaut intelligente selon la clé
    return {
      valeur: key === 'JOURS_FERIES' ? '' : 'false',
      nomCle: key
    };
  }

  getHolidaysList(): string[] {
    const config = this.getConfigByExactKey('JOURS_FERIES');
    if (!config || !config.valeur) return [];
    return config.valeur.split(',').filter((date: string) => date.trim() !== '');
  }

  addHoliday() {
    if (!this.selectedHolidayDate) return;

    const config = this.getConfigByExactKey('JOURS_FERIES');
    const currentHolidays = this.getHolidaysList();

    if (!currentHolidays.includes(this.selectedHolidayDate)) {
      currentHolidays.push(this.selectedHolidayDate);
      // On trie les dates pour faire propre
      currentHolidays.sort();
      config.valeur = currentHolidays.join(',');
      this.selectedHolidayDate = ''; // Reset l'input
    } else {
      alert("Cette date est déjà dans la liste.");
    }
  }

  removeHoliday(dateToRemove: string) {
    const config = this.getConfigByExactKey('JOURS_FERIES');
    const updatedHolidays = this.getHolidaysList().filter(d => d !== dateToRemove);
    config.valeur = updatedHolidays.join(',');
  }
}
