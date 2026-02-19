import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RhSupervisionComponent } from './rh-supervision.component';

describe('RhSupervisionComponent', () => {
  let component: RhSupervisionComponent;
  let fixture: ComponentFixture<RhSupervisionComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RhSupervisionComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(RhSupervisionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
