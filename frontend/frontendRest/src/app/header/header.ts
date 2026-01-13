import { Component } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-header',
  standalone: true,
  templateUrl: './header.html',
  styleUrls: ['./header.css']
})
export class Header {
  private apiUrl = '/api/incidents';
  
  constructor(private http: HttpClient) { }

  onReportIncident() {
    const incidentRequest = {
      shortDescription: "ETSTTESTETSETSETSTETSETSE",
      description: "das ist ein toller test",
      state: "1"
    };

    this.http.post(this.apiUrl, incidentRequest).subscribe({
      next: (response: any) => {
        console.log('Incident erfolgreich erstellt:', response);
      },
      error: (error: HttpErrorResponse) => {
        console.error('Fehler beim Erstellen des Incidents:', error);
      }
    });
  }
}