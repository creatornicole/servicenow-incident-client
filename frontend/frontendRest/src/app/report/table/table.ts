import { Component, Input } from '@angular/core';
import { IncidentService } from '../../shared/services/incident.service';
import { Incident } from '../../shared/models/incident.model';
import { CommonModule } from '@angular/common';
import { TableHeader } from './table-header/table-header';
import { IncidentRow } from './incident-row/incident-row';
import { Observable, map } from 'rxjs';

@Component({
  selector: 'app-table',
  standalone: true,
  imports: [CommonModule, TableHeader, IncidentRow],
  templateUrl: './table.html',
  styleUrl: './table.css',
})
export class Table {
  @Input() searchTerm = '';

  incidents$!: Observable<Incident[]>;

  constructor(private incidentService: IncidentService) {
    this.incidents$ = this.incidentService.getAll();
  }
}
