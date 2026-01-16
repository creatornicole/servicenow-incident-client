import { Component, Input, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { IncidentService } from '../../shared/services/incident.service';
import { IncidentRow } from './incident-row/incident-row';
import { TableHeader } from './table-header/table-header';
import { Observable } from 'rxjs';
import { Incident } from '../../shared/models/incident.model';
import { CreateIncidentDialog } from '../../create-incident-dialog/create-incident-dialog';

@Component({
  selector: 'app-table',
  standalone: true,
  imports: [CommonModule, TableHeader, IncidentRow, CreateIncidentDialog],
  templateUrl: './table.html',
})
export class Table implements OnInit {
  incidents$!: Observable<Incident[]>;

  constructor(private incidentService: IncidentService) {}

  ngOnInit() {
    this.incidentService.loadAll();
    this.incidents$ = this.incidentService.getIncidents();
  }

  onDeleteIncident(number: string) {
  if (!confirm(`Incident ${number} wirklich löschen?`)) {
    return;
  }

  this.incidentService.deleteIncident(number).subscribe({
    next: () => {
      this.incidentService.removeIncident(number);
    },
    error: () => {
      alert('Löschen fehlgeschlagen');
    }
  });
}

editingIncident: Incident | null = null;

onEditIncident(incident: Incident) {
  this.editingIncident = incident;
}

onUpdateIncident(data: {
  shortDescription: string;
  description: string;
}) {
  if (!this.editingIncident) return;

  this.incidentService
    .updateIncident(this.editingIncident.number, data)
    .subscribe(updated => {
      this.incidentService.removeIncident(updated.number);
      this.incidentService.addIncident(updated);
      this.editingIncident = null;
    });
}


}
