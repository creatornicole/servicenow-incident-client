import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class IncidentService {
  private apiUrl = '/api/incidents';

  constructor(private http: HttpClient) { }

  createIncident(incidentNumber: string): Observable<any> {
    return this.http.post(`${this.apiUrl}?number=${incidentNumber}`, null);
  }
}