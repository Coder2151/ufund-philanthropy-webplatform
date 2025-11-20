import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { HelperBundlesComponent } from './helper-bundles.component';
import { BundleService, Bundle } from '../services/bundle.service';
import { BasketService } from '../services/basket.service';
import { of, throwError } from 'rxjs';
import { FormsModule } from '@angular/forms';

describe('HelperBundlesComponent', () => {
  let component: HelperBundlesComponent;
  let fixture: ComponentFixture<HelperBundlesComponent>;
  let bundleServiceSpy: jasmine.SpyObj<BundleService>;
  let basketServiceSpy: jasmine.SpyObj<BasketService>;

  beforeEach(async () => {
    const bSpy = jasmine.createSpyObj('BundleService', ['list']);
    const kSpy = jasmine.createSpyObj('BasketService', ['add']);
    
    bSpy.list.and.returnValue(of([]));

    await TestBed.configureTestingModule({
      imports: [HelperBundlesComponent, FormsModule],
      providers: [
        { provide: BundleService, useValue: bSpy },
        { provide: BasketService, useValue: kSpy }
      ]
    })
    .compileComponents();

    bundleServiceSpy = TestBed.inject(BundleService) as jasmine.SpyObj<BundleService>;
    basketServiceSpy = TestBed.inject(BasketService) as jasmine.SpyObj<BasketService>;
    fixture = TestBed.createComponent(HelperBundlesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should fetch bundles on init', () => {
    expect(bundleServiceSpy.list).toHaveBeenCalled();
  });

  it('should filter bundles', () => {
    const bundles: Bundle[] = [
      { id: '1', name: 'Alpha', price: 10, needIds: [], contents: {} },
      { id: '2', name: 'Beta', price: 20, needIds: [], contents: {} }
    ];
    component.bundles.set(bundles);
    
    component.search.set('alp');
    expect(component.filtered().length).toBe(1);
    expect(component.filtered()[0].name).toBe('Alpha');
  });

  it('should manage quantities', () => {
    expect(component.getQuantity('1')).toBe(1);
    component.setQuantity('1', 5);
    expect(component.getQuantity('1')).toBe(5);
  });

  it('should add to basket', fakeAsync(() => {
    const bundle: Bundle = { id: '1', name: 'B1', price: 10, needIds: [], contents: {} };
    basketServiceSpy.add.and.returnValue(of({ items: [] }));
    
    component.setQuantity('1', 2);
    component.add(bundle);
    
    expect(basketServiceSpy.add).toHaveBeenCalledWith({ kind: 'bundle', id: '1', quantity: 2 });
    expect(component.toast()).toContain('Added 2');
    tick(2500);
    expect(component.toast()).toBe('');
    expect(component.getQuantity('1')).toBe(1); // Should reset
  }));

  it('should not add if quantity is invalid', () => {
    const bundle: Bundle = { id: '1', name: 'B1', price: 10, needIds: [], contents: {} };
    component.setQuantity('1', 0);
    
    component.add(bundle);
    
    expect(basketServiceSpy.add).not.toHaveBeenCalled();
    expect(component.toast()).toContain('greater than 0');
  });

  it('should handle add error', () => {
    const bundle: Bundle = { id: '1', name: 'B1', price: 10, needIds: [], contents: {} };
    basketServiceSpy.add.and.returnValue(throwError(() => new Error('Add failed')));
    
    component.add(bundle);
    
    expect(component.toast()).toBe('Add failed');
  });
});
