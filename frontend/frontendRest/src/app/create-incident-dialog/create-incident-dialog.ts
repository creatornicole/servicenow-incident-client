import { Component, EventEmitter, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { INCIDENT_STATES } from '../shared/models/incident.state';

@Component({
  selector: 'app-create-incident-dialog',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './create-incident-dialog.html',
  styleUrl: './create-incident-dialog.css',
})
export class CreateIncidentDialog {
  shortDescription = '';
  description = '';

  @Output() cancel = new EventEmitter<void>();
  @Output() submit = new EventEmitter<{
    shortDescription: string;
    description: string;
  }>();

  onCancel() {
    this.cancel.emit();
  }

  onSubmit() {
    if (!this.shortDescription.trim() || !this.description.trim()) {
      alert('Bitte alle Pflichtfelder ausfüllen.');
      return;
    }

    this.submit.emit({
      shortDescription: this.shortDescription,
      description: this.description,
    });
  }
}