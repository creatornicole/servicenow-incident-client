import { Component } from '@angular/core';
import { IncidentService } from '../../../shared/services/incident.service';

@Component({
  selector: 'app-date-dropdown',
  imports: [],
  templateUrl: './date-dropdown.html',
  styleUrl: './date-dropdown.css',
})
export class DateDropdown {
constructor(private incidentService: IncidentService) {}

  onDateFilterChange(event: Event) {
  const value = (event.target as HTMLSelectElement).value;

  if (value === 'yesterday') {
    this.incidentService.loadByDateRange();
  } else {
    this.incidentService.loadAll();
  }
  }
}
