import { Component, Input } from '@angular/core';
import { Incident } from '../../../shared/models/incident.model';
import { DatePipe } from '@angular/common';

@Component({
  selector: 'app-incident-row',
  standalone: true,
  imports: [DatePipe],
  templateUrl: './incident-row.html',
  styleUrl: './incident-row.css',
})
export class IncidentRow {
  @Input() incident!: Incident;
}
