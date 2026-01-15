import { Component } from '@angular/core';
import { Searchbar } from './searchbar/searchbar';
import { Sorting } from './sorting/sorting';
import { Table } from './table/table';

@Component({
  selector: 'app-report',
  imports: [Searchbar, Sorting, Table],
  templateUrl: './report.html',
  styleUrl: './report.css',
})
export class Report {

}
