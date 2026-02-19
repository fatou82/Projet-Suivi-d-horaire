import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })

export class AlerteService {
  private apiUrl = 'http://localhost:8080/api/manager/alertes';
  private rhUrl = 'http://localhost:8080/api/rh/alertes';

  constructor(private http: HttpClient) {}

  // Récupère les alertes  pour un manager donné

  // Récupère l'historique des alertes avec filtres optionnels pour la date et le type
  getHistorique(managerId: number, date?: string, type?: string): Observable<any[]> {
    let params = new HttpParams();
    if (date) params = params.set('date', date);
    if (type) params = params.set('type', type);

    return this.http.get<any[]>(`${this.apiUrl}/historique/${managerId}`, { params });
  }

  // Permet d'arbitrer une alerte donnée avec justification et indication de déductibilité
  arbitrer(id: number, justification: string, estDeductible: boolean): Observable<any> {
    return this.http.post(`${this.apiUrl}/${id}/arbitrer`, { justification, estDeductible });
  }

  // Appelle le scan dynamique du backend
  forcerScan(): Observable<any> {
    return this.http.post(`${this.apiUrl}/forcer-scan`, {});
  }

  // Alerte pour le service RH

  // Récupère l'historique global des alertes avec filtres optionnels pour la date et le type
  getHistoriqueGlobalRH(debut: string, fin: string, type: string, employeId: number | null): Observable<any[]> {
    let params = new HttpParams();

    // On n'ajoute QUE si la valeur existe et n'est pas une chaîne vide
    if (debut) params = params.set('debut', debut);
    if (fin) params = params.set('fin', fin);
    if (type && type !== '') params = params.set('type', type);
    if (employeId) params = params.set('employeId', employeId.toString());

    return this.http.get<any[]>(`${this.rhUrl}/historique-global`, { params });
  }

  // Récupère les alertes de supervision pour le service RH
  getSupervisionRH(): Observable<any[]> {
    return this.http.get<any[]>(`${this.rhUrl}/supervision`);
  }

  forcerScanRH(): Observable<any> {
    // Utilisez rhUrl au lieu de apiUrl
    return this.http.post(`${this.rhUrl}/forcer-scan-rh`, {});
  }

  // Récupère les alertes des employés sans managers (Arbitrage direct RH)
  arbitrerRH(id: number, justification: string, estDeductible: boolean): Observable<any> {
    return this.http.post(`${this.rhUrl}/${id}/arbitrer`, { justification, estDeductible });
  }
}
