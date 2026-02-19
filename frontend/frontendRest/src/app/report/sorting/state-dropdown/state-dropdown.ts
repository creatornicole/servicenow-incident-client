import { Component, OnInit } from '@angular/core';
import { IncidentService } from '../../../shared/services/incident.service';

@Component({
  selector: 'app-state-dropdown',
  standalone: true,
  templateUrl: './state-dropdown.html',
  styleUrl: './state-dropdown.css',
})
export class StateDropdown implements OnInit {
  selectedState = '';

  constructor(private incidentService: IncidentService) {}

  ngOnInit() {
    // subscribe to filter-state, to synchronize dropdown
    this.incidentService.getFilter().subscribe(filter => {
      this.selectedState = filter.state ?? '';
    });
  }

  onStateChange(value: string) {
    this.incidentService.setStateFilter(value || null);
  }
}
