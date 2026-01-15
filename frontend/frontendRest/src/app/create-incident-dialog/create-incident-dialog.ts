import { Component, EventEmitter, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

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
    this.submit.emit({
      shortDescription: this.shortDescription,
      description: this.description,
    });
  }
}
