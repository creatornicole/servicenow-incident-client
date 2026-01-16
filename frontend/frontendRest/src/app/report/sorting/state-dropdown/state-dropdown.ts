import { Component } from '@angular/core';
import { IncidentService } from '../../../shared/services/incident.service';

@Component({
  selector: 'app-state-dropdown',
  standalone: true,
  templateUrl: './state-dropdown.html',
  styleUrl: './state-dropdown.css',
})
export class StateDropdown {

  constructor(private incidentService: IncidentService) {}

  onStateChange(state: string) {

    if (!state) {
      this.incidentService.loadAll();
    } else {
      this.incidentService.loadByState(state);
    }
  }
}
