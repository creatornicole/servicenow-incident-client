import { Component } from '@angular/core';
import { DateDropdown } from './date-dropdown/date-dropdown';
import { StateDropdown } from './state-dropdown/state-dropdown';

@Component({
  selector: 'app-sorting',
  imports: [DateDropdown, StateDropdown],
  templateUrl: './sorting.html',
  styleUrl: './sorting.css',
})
export class Sorting {

}
