import { Component, EventEmitter, Output } from '@angular/core';

@Component({
  selector: 'app-header',
  standalone: true,
  templateUrl: './header.html',
  styleUrls: ['./header.css']
})
export class Header {
  @Output() reportIncident = new EventEmitter<void>();

  onReportClick() {
    this.reportIncident.emit();
  }
}