import { Component, Input, OnInit } from '@angular/core';
import { TableHeader } from './table-header/table-header';
import { IncidentRow } from './incident-row/incident-row';
import { IncidentService } from '../../shared/services/incident.service';
import { CommonModule } from '@angular/common';
import { Incident } from '../../shared/models/incident.model';

@Component({
  selector: 'app-table',
  imports: [TableHeader, IncidentRow, CommonModule],
  templateUrl: './table.html',
  styleUrl: './table.css',
})
export class Table implements OnInit {
  @Input() searchTerm = '';

  incidents: Incident[] = [];
  filtered: Incident[] = [];

  constructor(private incidentService: IncidentService) {}

  ngOnInit() {
    this.loadIncidents();
  }

  loadIncidents() {
  this.incidentService.getAll().subscribe(data => {
    console.log('INCIDENTS FROM BACKEND:', data);

    this.incidents = data;
    this.filtered = data;
  });
  }

}