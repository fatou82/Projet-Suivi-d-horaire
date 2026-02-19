import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GestionEquipesComponent } from './rh-gestion-equipe.component';

describe('GestionEquipesComponent', () => {
  let component: GestionEquipesComponent;
  let fixture: ComponentFixture<GestionEquipesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GestionEquipesComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(GestionEquipesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
