import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RhRapportComponent } from './rh-rapport.component';

describe('RhRapportComponent', () => {
  let component: RhRapportComponent;
  let fixture: ComponentFixture<RhRapportComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RhRapportComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(RhRapportComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
