import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RhDemandeCongeComponent } from './rh-demande-conge.component';

describe('RhDemandeCongeComponent', () => {
  let component: RhDemandeCongeComponent;
  let fixture: ComponentFixture<RhDemandeCongeComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RhDemandeCongeComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(RhDemandeCongeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
