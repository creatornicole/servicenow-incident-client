import { Component, OnInit } from '@angular/core';
import { StatsCard } from '../stats-card/stats-card';
import { IncidentService } from '../shared/services/incident.service';
import { Incident } from '../shared/models/incident.model';

@Component({
  selector: 'app-stats',
  standalone: true,
  imports: [StatsCard],
  templateUrl: './stats.html',
  styleUrl: './stats.css',
})
export class Stats implements OnInit {

  total = 0;
  new = 0;
  open = 0;
  inProgress = 0;
  onHold = 0;
  resolved = 0;
  closed = 0;
  canceled = 0;

  constructor(private incidentService: IncidentService) {}

  ngOnInit() {
    this.incidentService.getIncidents().subscribe(incidents => {
      this.calculateStats(incidents);
    });
  }

  private calculateStats(incidents: Incident[]) {
    this.total = incidents.length;

    this.new        = incidents.filter(i => i.state === '1').length;
    this.inProgress = incidents.filter(i => i.state === '2').length;
    this.onHold     = incidents.filter(i => i.state === '3').length;
    this.resolved   = incidents.filter(i => i.state === '6').length;
    this.closed     = incidents.filter(i => i.state === '7').length;
    this.canceled   = incidents.filter(i => i.state === '8').length;
    this.open = this.new + this.inProgress + this.onHold;

  }
}
