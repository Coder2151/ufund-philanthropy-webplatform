import { ComponentFixture, TestBed } from '@angular/core/testing';
import { AdminComponent } from './admin.component';
import { NeedService, Need } from '../services/need.service';
import { ReactiveFormsModule } from '@angular/forms';
import { of, throwError } from 'rxjs';
import { ActivatedRoute } from '@angular/router';

describe('AdminComponent', () => {
  let component: AdminComponent;
  let fixture: ComponentFixture<AdminComponent>;
  let needServiceSpy: jasmine.SpyObj<NeedService>;

  beforeEach(async () => {
    const spy = jasmine.createSpyObj('NeedService', ['create']);
    spy.create.and.returnValue(of({} as Need));

    await TestBed.configureTestingModule({
      imports: [AdminComponent, ReactiveFormsModule],
      providers: [
        { provide: NeedService, useValue: spy },
        { provide: ActivatedRoute, useValue: {} }
      ]
    })
    .compileComponents();

    needServiceSpy = TestBed.inject(NeedService) as jasmine.SpyObj<NeedService>;
    fixture = TestBed.createComponent(AdminComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should toggle category', () => {
    component.toggleCategory('Food');
    expect(component.isSelected('Food')).toBeTrue();
    
    component.toggleCategory('Food');
    expect(component.isSelected('Food')).toBeFalse();
  });

  it('should submit valid form', () => {
    component.form.patchValue({
      id: '1',
      name: 'Test Need',
      price: 10,
      quantity: 5,
      priority: 'MEDIUM'
    });
    
    component.submit();
    
    expect(needServiceSpy.create).toHaveBeenCalled();
    expect(component.message).toBe('Saved.');
  });

  it('should not submit invalid form', () => {
    component.form.patchValue({ name: '' }); // Invalid
    component.submit();
    expect(needServiceSpy.create).not.toHaveBeenCalled();
  });

  it('should handle submit error', () => {
    component.form.patchValue({
      id: '1',
      name: 'Test Need',
      price: 10,
      quantity: 5,
      priority: 'MEDIUM'
    });
    needServiceSpy.create.and.returnValue(throwError(() => new Error('Error')));
    
    component.submit();
    
    expect(component.error).toBe('Error');
  });
});
