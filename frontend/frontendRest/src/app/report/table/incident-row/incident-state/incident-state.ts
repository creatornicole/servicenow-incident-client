// incident-state.ts
import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-incident-state',
  standalone: true,
  imports: [CommonModule],
  template: `<span class="badge" [ngClass]="stateClass">{{ stateName }}</span>`,
  styleUrls: ['./incident-state.css'],
})
export class IncidentState {
  @Input() state!: string; // <--- String vom Backend

  // Mapping als Zahl → Text
  stateMapping: { [key: number]: string } = {
    1: 'New',
    2: 'In Progress',
    3: 'On Hold',
    6: 'Resolved',
    7: 'Closed',
    8: 'Canceled'
  };

  get stateName(): string {
    const num = Number(this.state); // String → Zahl
    return this.stateMapping[num] || 'Unknown';
  }

  get stateClass(): string {
    return this.stateName.toLowerCase().replace(/\s/g, '_');
  }
}
