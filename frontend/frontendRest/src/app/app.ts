import { Component, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Header } from './header/header';
import { Stats } from './stats/stats';
import { Searchbar } from './report/searchbar/searchbar';
import { Report } from './report/report';
import { CommonModule } from '@angular/common';
import { CreateIncidentDialog } from './create-incident-dialog/create-incident-dialog';
import { IncidentService } from './shared/services/incident.service';

@Component({
  selector: 'app-root',
  imports: [Header, Stats, Report, CommonModule, CreateIncidentDialog],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  protected readonly title = signal('frontendRest');
  constructor(private incidentService: IncidentService) {}

  showDialog = false;

  openDialog() {
    this.showDialog = true;
  }

  closeDialog() {
    this.showDialog = false;
  }

  handleSubmit(data: { shortDescription: string; description: string; }) {
    this.incidentService.createIncident(data).subscribe(() => {
      // reset filter and load all incidents
      this.incidentService.setStateFilter(null);
      this.closeDialog();
    });
  }
}
