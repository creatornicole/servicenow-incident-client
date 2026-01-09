import { Component, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Header } from './header/header';
import { Stats } from './stats/stats';
import { Searchbar } from './report/searchbar/searchbar';
import { Report } from './report/report';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, Header, Stats, Report],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  protected readonly title = signal('frontendRest');
}
