import { Component, OnInit } from '@angular/core';
import {DatePipe, NgClass} from '@angular/common';
import {AuditService} from '../../../core/services/audit/audit.service';
import { CommonModule } from '@angular/common';
import {FormsModule} from '@angular/forms';

@Component({
  selector: 'app-journal-audit',
  standalone: true,
  templateUrl: './journal-audit.component.html',
  imports: [
    NgClass,
    DatePipe,
    CommonModule,
    FormsModule,
  ],
  styleUrls: ['./journal-audit.component.css']
})
export class JournalAuditComponent implements OnInit {
  logs: any[] = [];
  filteredLogs: any[] = [];
  filterType: string = 'TOUT';
  searchTerm: string = '';
  currentPage: number = 1;
  itemsPerPage: number = 20;

  constructor(private auditService: AuditService) {}

  ngOnInit(): void {
    this.auditService.getLogs().subscribe(data => {
      this.logs = data;
      this.filteredLogs = data;
    });
  }

  applyFilter(type?: string) {
    if (type) this.filterType = type;
    this.currentPage = 1; // Reset à la page 1 lors d'un filtrage

    this.filteredLogs = this.logs.filter(log => {
      let matchesType = true;
      if (this.filterType === 'ADMIN') {
        matchesType = log.entiteCible === 'Poste' ||
          log.entiteCible === 'RegleConfiguration' ||
          log.actionType.includes('CREATE') ||
          log.actionType.includes('UPDATE_CONFIGS');
      } else if (this.filterType === 'MANUEL') {
        matchesType = log.actionType.includes('ACTIVATE') || log.actionType.includes('DEACTIVATE');
      }

      const term = this.searchTerm.toLowerCase();
      return matchesType && (
        (log.employe?.nom?.toLowerCase().includes(term)) ||
        (log.actionType?.toLowerCase().includes(term)) ||
        (log.details?.toLowerCase().includes(term)) ||
        (log.entiteCible?.toLowerCase().includes(term))
      );
    });
  }


  // 1. Découpage pour la vue
  get logsPagines() {
    const startIndex = (this.currentPage - 1) * this.itemsPerPage;
    return this.filteredLogs.slice(startIndex, startIndex + this.itemsPerPage);
  }

  // 2. Calcul du nombre de pages
  get totalPages(): number {
    return Math.ceil(this.filteredLogs.length / this.itemsPerPage);
  }

  // 3. Navigation
  goToPage(page: number): void {
    if (page >= 1 && page <= this.totalPages) {
      this.currentPage = page;
    }
  }
}
