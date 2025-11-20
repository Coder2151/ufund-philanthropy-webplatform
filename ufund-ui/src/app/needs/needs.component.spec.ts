import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { NeedsComponent } from './needs.component';
import { NeedService, Need } from '../services/need.service';
import { AuthService } from '../services/auth.service';
import { BasketService } from '../services/basket.service';
import { ActivatedRoute } from '@angular/router';
import { of, throwError } from 'rxjs';
import { FormsModule } from '@angular/forms';

describe('NeedsComponent', () => {
  let component: NeedsComponent;
  let fixture: ComponentFixture<NeedsComponent>;
  let needServiceSpy: jasmine.SpyObj<NeedService>;
  let authServiceSpy: jasmine.SpyObj<AuthService>;
  let basketServiceSpy: jasmine.SpyObj<BasketService>;

  beforeEach(async () => {
    const nSpy = jasmine.createSpyObj('NeedService', ['list']);
    const aSpy = jasmine.createSpyObj('AuthService', ['isHelper']);
    const bSpy = jasmine.createSpyObj('BasketService', ['add']);

    nSpy.list.and.returnValue(of([]));
    aSpy.isHelper.and.returnValue(true);

    await TestBed.configureTestingModule({
      imports: [NeedsComponent, FormsModule],
      providers: [
        { provide: NeedService, useValue: nSpy },
        { provide: AuthService, useValue: aSpy },
        { provide: BasketService, useValue: bSpy },
        { provide: ActivatedRoute, useValue: {} }
      ]
    })
    .compileComponents();

    needServiceSpy = TestBed.inject(NeedService) as jasmine.SpyObj<NeedService>;
    authServiceSpy = TestBed.inject(AuthService) as jasmine.SpyObj<AuthService>;
    basketServiceSpy = TestBed.inject(BasketService) as jasmine.SpyObj<BasketService>;
    fixture = TestBed.createComponent(NeedsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should fetch needs on init', () => {
    expect(needServiceSpy.list).toHaveBeenCalled();
  });

  it('should toggle category', () => {
    component.toggleCategory('Food');
    expect(component.isSelected('Food')).toBeTrue();
    
    component.toggleCategory('Food');
    expect(component.isSelected('Food')).toBeFalse();
  });

  it('should clear filters', () => {
    component.selectedCats.set(['Food']);
    component.search.set('test');
    
    component.clearFilters();
    
    expect(component.selectedCats().length).toBe(0);
    expect(component.search()).toBe('');
    expect(needServiceSpy.list).toHaveBeenCalled();
  });

  it('should add to basket', fakeAsync(() => {
    const need: Need = { id: '1', name: 'N1', price: 10, quantity: 5, categories: [], priority: 'MEDIUM' };
    basketServiceSpy.add.and.returnValue(of({ items: [] }));
    
    component.setQuantityForNeed('1', 2);
    component.addToBasket(need);
    
    expect(basketServiceSpy.add).toHaveBeenCalledWith({ kind: 'need', id: '1', quantity: 2 });
    expect(component.message()).toContain('Added 2');
    tick(4000);
    expect(component.message()).toBe('');
  }));

  it('should not add invalid quantity', fakeAsync(() => {
    const need: Need = { id: '1', name: 'N1', price: 10, quantity: 5, categories: [], priority: 'MEDIUM' };
    component.setQuantityForNeed('1', 0);
    
    component.addToBasket(need);
    
    expect(basketServiceSpy.add).not.toHaveBeenCalled();
    expect(component.message()).toContain('greater than 0');
    tick(4000);
    expect(component.message()).toBe('');
  }));

  it('should handle add error', fakeAsync(() => {
    const need: Need = { id: '1', name: 'N1', price: 10, quantity: 5, categories: [], priority: 'MEDIUM' };
    basketServiceSpy.add.and.returnValue(throwError(() => new Error('Add failed')));
    
    component.addToBasket(need);
    
    expect(component.message()).toContain('Failed to add');
    tick(4000);
    expect(component.message()).toBe('');
  }));
});
