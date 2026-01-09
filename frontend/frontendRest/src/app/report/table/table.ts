import { Component, Input, OnChanges } from '@angular/core';
import { INCIDENTS, Incident } from './mock/incidents.mock';
import { TableHeader } from './table-header/table-header';
import { IncidentRow } from './incident-row/incident-row';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-table',
  imports: [TableHeader, IncidentRow, CommonModule],
  templateUrl: './table.html',
  styleUrl: './table.css',
})
export class Table implements OnChanges {
  @Input() searchTerm = '';

  incidents: Incident[] = INCIDENTS;
  filtered: Incident[] = INCIDENTS;

  ngOnChanges() {
    this.applyFilter();
  }

  applyFilter() {
    const term = this.searchTerm.toLowerCase();

    this.filtered = this.incidents.filter(i =>
      i.id.toLowerCase().includes(term) ||
      i.title.toLowerCase().includes(term) ||
      i.description.toLowerCase().includes(term)
    );
  }
}