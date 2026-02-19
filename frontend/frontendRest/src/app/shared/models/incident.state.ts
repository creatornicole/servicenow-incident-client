export interface IncidentStateOption {
  id: number;
  label: string;
  value: string;
}

export const INCIDENT_STATES: IncidentStateOption[] = [
  { id: 1, label: 'New', value: 'NEW' },
  { id: 2, label: 'In Progress', value: 'IN_PROGRESS' },
  { id: 3, label: 'On Hold', value: 'ON_HOLD' },
  { id: 6, label: 'Resolved', value: 'RESOLVED' },
  { id: 7, label: 'Closed', value: 'CLOSED' },
  { id: 8, label: 'Canceled', value: 'CANCELED' },
];
