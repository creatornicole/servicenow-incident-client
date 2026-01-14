import { Component, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Header } from './header/header';
import { Stats } from './stats/stats';
import { Searchbar } from './report/searchbar/searchbar';
import { Report } from './report/report';
import { CommonModule } from '@angular/common';
import { CreateIncidentDialog } from './create-incident-dialog/create-incident-dialog';

@Component({
  selector: 'app-root',
  imports: [Header, Stats, Report, CommonModule, CreateIncidentDialog],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  protected readonly title = signal('frontendRest');

  showDialog = false;

  openDialog() {
    this.showDialog = true;
  }

  closeDialog() {
    this.showDialog = false;
  }

  handleSubmit(data: any) {
    console.log('NEW INCIDENT:', data);
    this.closeDialog();
  }
}
