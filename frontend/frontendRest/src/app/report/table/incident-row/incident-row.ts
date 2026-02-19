import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Incident } from '../../../shared/models/incident.model';
import { CommonModule } from '@angular/common';
import { IncidentState } from './incident-state/incident-state';

@Component({
  selector: 'app-incident-row',
  standalone: true,
  imports: [CommonModule, IncidentState],
  templateUrl: './incident-row.html',
  styleUrls: ['./incident-row.css'],
})
export class IncidentRow {
  @Input() incident!: Incident;
  @Output() delete = new EventEmitter<string>();
  @Output() edit = new EventEmitter<Incident>();

  editIncident() {
  this.edit.emit(this.incident);
  }

  deleteIncident() {
    this.delete.emit(this.incident.number);
  }
}
