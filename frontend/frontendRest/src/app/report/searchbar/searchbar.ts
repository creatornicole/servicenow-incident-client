import { Component, OnInit } from '@angular/core';
import { IncidentService } from '../../shared/services/incident.service';

@Component({
  selector: 'app-searchbar',
  standalone: true,
  templateUrl: './searchbar.html',
  styleUrl: './searchbar.css',
})
export class Searchbar implements OnInit {
  searchTerm = '';

  constructor(private incidentService: IncidentService) {}

  ngOnInit() {
    this.incidentService.getFilter().subscribe(filter => {
      this.searchTerm = filter.searchTerm;
    });
  }

  onSearch(value: string) {
    this.incidentService.setSearchTerm(value);
  }
}
