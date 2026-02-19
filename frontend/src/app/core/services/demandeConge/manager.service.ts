import { Injectable } from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';

@Injectable({ providedIn: 'root' })

export class ManagerService {
  private apiUrl = 'http://localhost:8080/api/manager/demandes';

  constructor(private http: HttpClient) { }

  // Récupère les demandes de son équipe uniquement
  getDemandesEquipe(managerId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/equipe/${managerId}`);
  }

  // Avis favorable du manager
  validerDemande(id: number): Observable<any> {
    return this.http.post(`${this.apiUrl}/${id}/valider`, {});
  }

  // Refus du manager
  refuserDemande(id: number): Observable<any> {
    return this.http.post(`${this.apiUrl}/${id}/refuser`, {});
  }
}
