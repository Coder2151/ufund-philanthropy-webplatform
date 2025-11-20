import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { BasketComponent } from './basket.component';
import { BasketService, BasketItem } from '../services/basket.service';
import { of, throwError, Subject } from 'rxjs';
import { CurrencyPipe } from '@angular/common';

describe('BasketComponent', () => {
  let component: BasketComponent;
  let fixture: ComponentFixture<BasketComponent>;
  let basketServiceSpy: jasmine.SpyObj<BasketService>;
  let stateSubject: Subject<{ items: BasketItem[] }>;

  beforeEach(async () => {
    stateSubject = new Subject<{ items: BasketItem[] }>();
    const spy = jasmine.createSpyObj('BasketService', ['view', 'remove', 'checkout', 'clear'], {
      state$: stateSubject.asObservable()
    });
    spy.view.and.returnValue(of({ items: [] }));

    await TestBed.configureTestingModule({
      imports: [BasketComponent],
      providers: [
        { provide: BasketService, useValue: spy },
        CurrencyPipe
      ]
    })
    .compileComponents();

    basketServiceSpy = TestBed.inject(BasketService) as jasmine.SpyObj<BasketService>;
    fixture = TestBed.createComponent(BasketComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should refresh basket on init', () => {
    expect(basketServiceSpy.view).toHaveBeenCalled();
  });

  it('should update items from state subscription', () => {
    const items: BasketItem[] = [{ kind: 'need', id: '1', quantity: 2, price: 10 }];
    stateSubject.next({ items });
    expect(component.items()).toEqual(items);
  });

  it('should aggregate items correctly', () => {
    const items: BasketItem[] = [
      { kind: 'need', id: '1', quantity: 2, price: 10 },
      { kind: 'need', id: '1', quantity: 3, price: 10 },
      { kind: 'bundle', id: '2', quantity: 1, price: 20 }
    ];
    component.items.set(items);
    
    const aggregated = component.aggregatedItems();
    expect(aggregated.length).toBe(2);
    expect(aggregated.find(i => i.kind === 'need')?.quantity).toBe(5);
    expect(aggregated.find(i => i.kind === 'bundle')?.quantity).toBe(1);
  });

  it('should calculate total', () => {
    const items: BasketItem[] = [
      { kind: 'need', id: '1', quantity: 2, price: 10 }, // 20
      { kind: 'bundle', id: '2', quantity: 1, price: 20 } // 20
    ];
    component.items.set(items);
    expect(component.getBasketTotal()).toBe(40);
  });

  it('should remove item', () => {
    const items: BasketItem[] = [{ kind: 'need', id: '1', quantity: 1, price: 10 }];
    component.items.set(items);
    basketServiceSpy.remove.and.returnValue(of({ items: [] }));
    
    component.remove(0);
    
    expect(basketServiceSpy.remove).toHaveBeenCalledWith(0);
  });

  it('should checkout', fakeAsync(() => {
    basketServiceSpy.checkout.and.returnValue(of({ total: 100, totalQuantity: 5, items: [] }));
    
    component.checkout();
    
    expect(component.message()).toContain('Checkout successful');
    tick(1500);
    expect(basketServiceSpy.view).toHaveBeenCalledTimes(2); // Init + Refresh
  }));

  it('should handle checkout error', () => {
    basketServiceSpy.checkout.and.returnValue(throwError(() => ({ error: { error: 'Checkout failed' } })));
    
    component.checkout();
    
    expect(component.message()).toContain('Checkout failed');
  });

  it('should clear basket', () => {
    basketServiceSpy.clear.and.returnValue(of({ items: [] }));
    
    component.clear();
    
    expect(basketServiceSpy.clear).toHaveBeenCalled();
    expect(component.message()).toBe('Basket cleared');
  });
});
