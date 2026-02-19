import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EmployeDemandeCongeComponent } from './employe-demande-conge.component';

describe('EmployeDemandeCongeComponent', () => {
  let component: EmployeDemandeCongeComponent;
  let fixture: ComponentFixture<EmployeDemandeCongeComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EmployeDemandeCongeComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(EmployeDemandeCongeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
