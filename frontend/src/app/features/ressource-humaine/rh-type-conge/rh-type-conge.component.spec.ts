import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RhTypeCongeComponent } from './rh-type-conge.component';

describe('RhTypeCongeComponent', () => {
  let component: RhTypeCongeComponent;
  let fixture: ComponentFixture<RhTypeCongeComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RhTypeCongeComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(RhTypeCongeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
