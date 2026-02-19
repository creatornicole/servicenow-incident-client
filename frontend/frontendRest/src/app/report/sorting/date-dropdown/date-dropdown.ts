import { Component, OnInit } from '@angular/core';
import { IncidentService } from '../../../shared/services/incident.service';

@Component({
  selector: 'app-date-dropdown',
  imports: [],
  templateUrl: './date-dropdown.html',
  styleUrl: './date-dropdown.css',
})
export class DateDropdown implements OnInit {
  selectedDate = 'all';

  constructor(private incidentService: IncidentService) {}

  ngOnInit() {
    this.incidentService.getFilter().subscribe(filter => {
      this.selectedDate = filter.date;
    });
  }

  onDateFilterChange(value: string) {
    this.incidentService.setDateFilter(value);
  }
}
