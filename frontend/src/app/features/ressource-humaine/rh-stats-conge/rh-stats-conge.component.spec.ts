import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RhStatsCongeComponent } from './rh-stats-conge.component';

describe('RhStatsCongeComponent', () => {
  let component: RhStatsCongeComponent;
  let fixture: ComponentFixture<RhStatsCongeComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RhStatsCongeComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(RhStatsCongeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
