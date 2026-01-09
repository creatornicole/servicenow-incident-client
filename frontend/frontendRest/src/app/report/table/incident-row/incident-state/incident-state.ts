import { CommonModule } from '@angular/common';
import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-incident-state',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './incident-state.html',
  styleUrl: './incident-state.css',
})
export class IncidentState {
  @Input() state!: string;
}
