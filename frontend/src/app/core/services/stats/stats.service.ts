import { Injectable } from '@angular/core';
import {HttpClient, HttpParams} from '@angular/common/http';
import {Observable} from 'rxjs';

@Injectable({ providedIn: 'root' })
export class StatsService {
  private apiUrl = 'http://localhost:8080/api/stats';
  constructor(private http: HttpClient) {}

  // Récupère le résumé global des statistiques RH
  getSummary(): Observable<any> {
    return this.http.get(`${this.apiUrl}/summary`);
  }

  // Récupère le résumé des statistiques pour un manager spécifique
  getManagerSummary(managerId: number, debut?: string, fin?: string): Observable<any> {
    let params = new HttpParams();
    if (debut) params = params.set('debut', debut);
    if (fin) params = params.set('fin', fin);

    return this.http.get(`${this.apiUrl}/manager/${managerId}`, { params });
  }

  getEmployeSummary(id: number): Observable<any> {
    return this.http.get(`${this.apiUrl}/employe/${id}`);
  }

  getAdminStats(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/admin`);
  }
}
