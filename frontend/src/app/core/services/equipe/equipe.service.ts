import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class EquipeService {
  private apiUrl = 'http://localhost:8080/api/rh/equipes';

  constructor(private http: HttpClient) { }

  // Récupère la liste de tous les employés ayant le rôle MANAGER
  getManagers(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/managers`);
  }

  // Récupère les employés actifs sans manager et sans rôles administratifs
  getDisponibles(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/disponibles`);
  }

  // Récupère les membres rattachés à un manager spécifique
  getMembresEquipe(managerId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/${managerId}/membres`);
  }
   // Affecte une liste d'employés à un manager
  ajouterMembres(managerId: number, employesIds: number[], nomEquipeSaisi: string): Observable<any> {
    const url = `${this.apiUrl}/${managerId}/add-membres?nomEquipe=${encodeURIComponent(nomEquipeSaisi)}`;
    return this.http.post(url, employesIds);
  }

  // Récupère les managers avec leurs équipes actives
  getManagersActifs(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/actifs`);
  }

  // Retire un membre d'un manager
  retirerMembre(managerId: number, employeId: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${managerId}/membres/${employeId}`);
  }

  // Renomme l'équipe d'un manager
  renommerEquipe(managerId: number, nouveauNom: string): Observable<any> {
    return this.http.put(`${this.apiUrl}/${managerId}/renommer?nouveauNom=${nouveauNom}`, {});
  }

  // Récupère les informations de l'équipe d'un manager
  getMonEquipe(managerId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/mon-equipe/${managerId}`);
  }
}
