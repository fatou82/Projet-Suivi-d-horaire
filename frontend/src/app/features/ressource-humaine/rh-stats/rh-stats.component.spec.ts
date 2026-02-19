import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RhStatsComponent } from './rh-stats.component';

describe('RhStatsComponent', () => {
  let component: RhStatsComponent;
  let fixture: ComponentFixture<RhStatsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RhStatsComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(RhStatsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
