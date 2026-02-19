import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class DemandeCongeService {
  private apiUrl = 'http://localhost:8080/api/demandes-conge';
  private typeApiUrl = 'http://localhost:8080/api/rh/types-conges';

  constructor(private http: HttpClient) { }

  // Créer une demande avec le motif inclus dans le payload
  creerDemande(demande: any): Observable<any> {
    return this.http.post(this.apiUrl, demande);
  }

  // Récupérer l'historique d'un employé
  getMesDemandes(employeId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/mon-historique/${employeId}`);
  }

  // Récupérer tous les types (pour le menu déroulant du formulaire)
  getAllTypes(): Observable<any[]> {
    return this.http.get<any[]>(this.typeApiUrl);
  }

  // Récupérer toutes les demandes (pour le RH)
  getToutesLesDemandes(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/toutes`);
  }

  // Validation finale par le RH
  validerDefinitivement(id: number): Observable<any> {
    return this.http.post(`${this.apiUrl}/${id}/valider-rh`, {});
  }

  // Refuser une demande
  refuserDemande(id: number): Observable<any> {
    return this.http.post(`${this.apiUrl}/${id}/refuser`, {});
  }

  // Annuler une demande (Remboursement solde + suppression effectifs si VALIDEE)
  annulerDemande(id: number): Observable<any> {
    return this.http.post(`${this.apiUrl}/${id}/annuler`, {});
  }

  // Nettoyer les demandes expirées (RH)
  nettoyerDemandesExpirees(): Observable<any> {
    return this.http.post(`${this.apiUrl}/nettoyer-expirees`, {});
  }

  // Saisie directe par le RH (Congé déjà validé)
  saisirCongeRH(saisie: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/saisie-rh`, saisie);
  }

  // Récupérer les stats de consommation par type pour un employé
  getStatsConsommation(employeId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/stats-consommation/${employeId}`);
  }

  // On ajoute aussi une méthode pour récupérer la liste des employés (besoin pour le formulaire RH)
  getListeEmployes(): Observable<any[]> {
    return this.http.get<any[]>('http://localhost:8080/api/employes');
  }

  // Récupérer les stats par ID
  getStatsParId(employeId: number, annee: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/stats/consommation/${employeId}?annee=${annee}`);
  }

  // Modifier une demande existante (PUT)
  modifierDemande(id: number, demande: any): Observable<any> {
    return this.http.put(`${this.apiUrl}/${id}`, demande);
  }
}
