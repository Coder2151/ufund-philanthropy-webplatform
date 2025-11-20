import { ComponentFixture, TestBed } from '@angular/core/testing';
import { NeedDetailComponent } from './need-detail.component';
import { NeedService, Need } from '../services/need.service';
import { AuthService } from '../services/auth.service';
import { BasketService } from '../services/basket.service';
import { ActivatedRoute } from '@angular/router';
import { Location } from '@angular/common';
import { of, throwError } from 'rxjs';
import { FormsModule } from '@angular/forms';

describe('NeedDetailComponent', () => {
  let component: NeedDetailComponent;
  let fixture: ComponentFixture<NeedDetailComponent>;
  let needServiceSpy: jasmine.SpyObj<NeedService>;
  let authServiceSpy: jasmine.SpyObj<AuthService>;
  let basketServiceSpy: jasmine.SpyObj<BasketService>;
  let locationSpy: jasmine.SpyObj<Location>;

  beforeEach(async () => {
    const nSpy = jasmine.createSpyObj('NeedService', ['get', 'update', 'delete']);
    const aSpy = jasmine.createSpyObj('AuthService', ['isManager', 'isHelper']);
    const bSpy = jasmine.createSpyObj('BasketService', ['add']);
    const lSpy = jasmine.createSpyObj('Location', ['back']);

    nSpy.get.and.returnValue(of({ id: '1', name: 'Need 1', price: 10, quantity: 5, categories: ['Cat1'], priority: 'MEDIUM' } as Need));
    nSpy.update.and.returnValue(of({ id: '1', name: 'Updated', price: 10, quantity: 5, categories: ['Cat1'], priority: 'MEDIUM' } as Need));
    nSpy.delete.and.returnValue(of(void 0));
    aSpy.isManager.and.returnValue(true);
    bSpy.add.and.returnValue(of({ items: [] }));

    await TestBed.configureTestingModule({
      declarations: [NeedDetailComponent],
      imports: [FormsModule],
      providers: [
        { provide: NeedService, useValue: nSpy },
        { provide: AuthService, useValue: aSpy },
        { provide: BasketService, useValue: bSpy },
        { provide: Location, useValue: lSpy },
        { 
          provide: ActivatedRoute, 
          useValue: { snapshot: { paramMap: { get: () => '1' } } } 
        }
      ]
    })
    .compileComponents();

    needServiceSpy = TestBed.inject(NeedService) as jasmine.SpyObj<NeedService>;
    authServiceSpy = TestBed.inject(AuthService) as jasmine.SpyObj<AuthService>;
    basketServiceSpy = TestBed.inject(BasketService) as jasmine.SpyObj<BasketService>;
    locationSpy = TestBed.inject(Location) as jasmine.SpyObj<Location>;
    fixture = TestBed.createComponent(NeedDetailComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should fetch need on init', () => {
    expect(needServiceSpy.get).toHaveBeenCalledWith('1');
    expect(component.need).toBeDefined();
    expect(component.categoriesStr).toBe('Cat1');
  });

  it('should save changes', () => {
    component.edit.name = 'Updated';
    component.save();
    
    expect(needServiceSpy.update).toHaveBeenCalled();
    expect(component.need?.name).toBe('Updated');
  });

  it('should add to basket', () => {
    spyOn(window, 'alert');
    component.addToBasket();
    expect(basketServiceSpy.add).toHaveBeenCalled();
    expect(window.alert).toHaveBeenCalledWith('Added to basket');
  });

  it('should delete need', () => {
    spyOn(window, 'confirm').and.returnValue(true);
    component.delete();
    expect(needServiceSpy.delete).toHaveBeenCalledWith('1');
    expect(locationSpy.back).toHaveBeenCalled();
  });

  it('should handle fetch error', () => {
    needServiceSpy.get.and.returnValue(throwError(() => new Error('Error')));
    component.ngOnInit();
    expect(component.errorMessage).toContain('Need not found');
  });

  it('should handle save error', () => {
    needServiceSpy.update.and.returnValue(throwError(() => new Error('Error')));
    component.save();
    expect(component.errorMessage).toContain('Failed to save');
  });

  it('should handle addToBasket error', () => {
    spyOn(window, 'alert');
    basketServiceSpy.add.and.returnValue(throwError(() => new Error('Error')));
    component.addToBasket();
    expect(window.alert).toHaveBeenCalledWith('Failed to add to basket');
  });

  it('should handle delete error', () => {
    spyOn(window, 'confirm').and.returnValue(true);
    needServiceSpy.delete.and.returnValue(throwError(() => new Error('Error')));
    component.delete();
    expect(component.errorMessage).toContain('Failed to remove need');
  });

  it('should not delete if not confirmed', () => {
    spyOn(window, 'confirm').and.returnValue(false);
    component.delete();
    expect(needServiceSpy.delete).not.toHaveBeenCalled();
  });

  it('should parse inputs correctly on save', () => {
    component.edit.price = 'invalid' as any;
    component.edit.quantity = 'invalid' as any;
    component.categoriesStr = ' a , b , ';
    
    component.save();
    
    const args = needServiceSpy.update.calls.mostRecent().args[1];
    expect(args.price).toBe(0);
    expect(args.quantity).toBe(0);
    expect(args.categories).toEqual(['a', 'b']);
  });
});
