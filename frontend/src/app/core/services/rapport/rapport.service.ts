import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class RapportService {
  private apiUrl = 'http://localhost:8080/api/rh/rapport/export/comptabilite';

  constructor(private http: HttpClient) {}

  exporterRapport(debut: string, fin: string, format: string): Observable<Blob> {
    const params = new HttpParams()
      .set('debut', debut)
      .set('fin', fin)
      .set('format', format);

    // responseType: 'blob' est crucial pour les fichiers binaires
    return this.http.get(this.apiUrl, { params, responseType: 'blob' });
  }
}
