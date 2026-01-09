import { Component, Input } from '@angular/core';
import { INCIDENTS, Incident } from '../mock/incidents.mock';
import { IncidentState } from './incident-state/incident-state';
import { DatePipe } from '@angular/common';

@Component({
  selector: 'app-incident-row',
  standalone: true,
  imports: [IncidentState, DatePipe],
  templateUrl: './incident-row.html',
  styleUrl: './incident-row.css',
})
export class IncidentRow {
    @Input() incident!: Incident;
}
