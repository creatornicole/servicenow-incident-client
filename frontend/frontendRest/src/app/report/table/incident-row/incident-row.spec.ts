import { ComponentFixture, TestBed } from '@angular/core/testing';

import { IncidentRow } from './incident-row';

describe('IncidentRow', () => {
  let component: IncidentRow;
  let fixture: ComponentFixture<IncidentRow>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [IncidentRow]
    })
    .compileComponents();

    fixture = TestBed.createComponent(IncidentRow);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
