import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ToBeErased } from './to-be-erased';

describe('ToBeErased', () => {
  let component: ToBeErased;
  let fixture: ComponentFixture<ToBeErased>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ToBeErased],
    }).compileComponents();

    fixture = TestBed.createComponent(ToBeErased);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
