import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ManagerGestionEquipeComponent } from './manager-gestion-equipe.component';

describe('ManagerGestionEquipeComponent', () => {
  let component: ManagerGestionEquipeComponent;
  let fixture: ComponentFixture<ManagerGestionEquipeComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ManagerGestionEquipeComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ManagerGestionEquipeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
