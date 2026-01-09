import { ComponentFixture, TestBed } from '@angular/core/testing';

import { StateDropdown } from './state-dropdown';

describe('StateDropdown', () => {
  let component: StateDropdown;
  let fixture: ComponentFixture<StateDropdown>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [StateDropdown]
    })
    .compileComponents();

    fixture = TestBed.createComponent(StateDropdown);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
