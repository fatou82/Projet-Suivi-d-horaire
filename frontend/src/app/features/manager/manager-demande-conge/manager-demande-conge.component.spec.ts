import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ManagerDemandeCongeComponent } from './manager-demande-conge.component';

describe('ManagerDemandeCongeComponent', () => {
  let component: ManagerDemandeCongeComponent;
  let fixture: ComponentFixture<ManagerDemandeCongeComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ManagerDemandeCongeComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ManagerDemandeCongeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
