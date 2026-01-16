import { Component } from '@angular/core';
import { IncidentService } from '../../shared/services/incident.service';

@Component({
  selector: 'app-searchbar',
  standalone: true,
  templateUrl: './searchbar.html',
  styleUrl: './searchbar.css',
})
export class Searchbar {

  constructor(private incidentService: IncidentService) {}

  onSearch(value: string) {
    console.log('SEARCH NUMBER:', value);
    this.incidentService.searchByNumber(value);
  }
}
