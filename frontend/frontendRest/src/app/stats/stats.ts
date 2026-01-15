import { Component } from '@angular/core';
import { StatsCard } from '../stats-card/stats-card';

@Component({
  selector: 'app-stats',
  imports: [StatsCard],
  templateUrl: './stats.html',
  styleUrl: './stats.css',
})
export class Stats {
  total = 20;
  open = 20;
  inProgress = 20;
  resolved = 20;
  canceled = 20;
  closed = 20;
  onHold = 20;
  new = 20;
}
