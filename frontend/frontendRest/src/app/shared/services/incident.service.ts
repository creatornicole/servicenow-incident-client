import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject } from 'rxjs';
import { Incident } from '../models/incident.model';

@Injectable({ providedIn: 'root' })
export class IncidentService {

  private filter$ = new BehaviorSubject<{
    state: string | null;
    date: string;
    searchTerm: string;
  }>({
    state: null,
    date: 'all',
    searchTerm: ''
  });

  private incidents$ = new BehaviorSubject<Incident[]>([]);

  constructor(private http: HttpClient) {}

  // observable for component
  getFilter() {
    return this.filter$.asObservable();
  }

  // filter setter
  setStateFilter(state: string | null) {
    this.filter$.next({
      state,
      date: 'all',    // reset date
      searchTerm: ''  // reset search
    });

    if (!state) {
      this.loadAll();
    } else {
      this.loadByState(state);
    }
  }

  setDateFilter(date: string) {
    this.filter$.next({
      state: null,    // reset state
      date,
      searchTerm: ''  // reset search
    });

    if (date === 'yesterday') {
      this.loadByDateRange();
    } else {
      this.loadAll();
    }
  }

  setSearchTerm(term: string) {
    this.filter$.next({
      state: null,  // reset state
      date: 'all',  // reset date
      searchTerm: term
    });

    if (!term || !term.trim()) {
      this.loadAll();
    } else {
      this.searchByNumber(term);
    }
  }

  /** INITIAL LOAD */
  loadAll() {
    this.http.get<Incident[]>('/api/incidents')
      .subscribe(data => this.incidents$.next(data));
  }

  /** STREAM FÜR TABLE */
  getIncidents() {
    return this.incidents$.asObservable();
  }

  /** CREATE INCIDENT */
createIncident(payload: {
  shortDescription: string;
  description: string;
  }) {
  return this.http.post<Incident>('/api/incidents', {
    short_description: payload.shortDescription,
    description: payload.description,
  });
  }

  /** ADD TO TABLE */
  addIncident(incident: Incident) {
    const current = this.incidents$.value;
    this.incidents$.next([incident, ...current]);
  }

  removeIncident(number: string) {
  const current = this.incidents$.value;
  const updated = current.filter(
    (i: Incident) => i.number !== number
  );
  this.incidents$.next(updated);
  }

  deleteIncident(number: string) {
    return this.http.delete(
      `/api/incidents?number=${number}`,
      { responseType: 'text' }
    );
  }

  loadByDateRange() {
  this.http
    .get<Incident[]>('/api/incidents', {
      params: {
        dateRange: 'true'
      }
    })
    .subscribe(data => this.incidents$.next(data));
}

loadByState(state: string) {
  this.http.get<Incident[]>('/api/incidents', {
    params: { state }
  }).subscribe(data => {
    this.incidents$.next(data);
  });
}

searchByNumber(number: string) {
  if (!number || !number.trim()) {
    this.loadAll();
    return;
  }

  this.http.get<Incident[]>('/api/incidents', {
    params: { number }
  }).subscribe(data => {
    this.incidents$.next(data);
  });
}

updateIncident(
  number: string,
  payload: {
    shortDescription: string;
    description: string;
  }
) {
  return this.http.patch<Incident>(
    `/api/incidents?number=${number}`,
    {
      short_description: payload.shortDescription,
      description: payload.description
    }
  );
}


}
