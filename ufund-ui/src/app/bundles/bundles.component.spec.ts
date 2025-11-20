import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { BundlesComponent } from './bundles.component';
import { BundleService, Bundle } from '../services/bundle.service';
import { BasketService } from '../services/basket.service';
import { of, throwError } from 'rxjs';

describe('BundlesComponent', () => {
  let component: BundlesComponent;
  let fixture: ComponentFixture<BundlesComponent>;
  let bundleServiceSpy: jasmine.SpyObj<BundleService>;
  let basketServiceSpy: jasmine.SpyObj<BasketService>;

  beforeEach(async () => {
    const bSpy = jasmine.createSpyObj('BundleService', ['list']);
    const kSpy = jasmine.createSpyObj('BasketService', ['add']);
    
    bSpy.list.and.returnValue(of([]));

    await TestBed.configureTestingModule({
      imports: [BundlesComponent],
      providers: [
        { provide: BundleService, useValue: bSpy },
        { provide: BasketService, useValue: kSpy }
      ]
    })
    .compileComponents();

    bundleServiceSpy = TestBed.inject(BundleService) as jasmine.SpyObj<BundleService>;
    basketServiceSpy = TestBed.inject(BasketService) as jasmine.SpyObj<BasketService>;
    fixture = TestBed.createComponent(BundlesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should fetch bundles on init', () => {
    expect(bundleServiceSpy.list).toHaveBeenCalled();
  });

  it('should handle fetch error', () => {
    bundleServiceSpy.list.and.returnValue(throwError(() => new Error('Fetch failed')));
    component.fetch();
    expect(component.error()).toBe('Fetch failed');
  });

  it('should add to basket', fakeAsync(() => {
    const bundle: Bundle = { id: '1', name: 'B1', price: 10, needIds: [], contents: {} };
    basketServiceSpy.add.and.returnValue(of({ items: [] }));
    
    component.add(bundle);
    
    expect(basketServiceSpy.add).toHaveBeenCalledWith({ kind: 'bundle', id: '1' });
    expect(component.toast()).toContain('Added "B1"');
    tick(1200);
    expect(component.toast()).toBe('');
  }));

  it('should handle add to basket error', fakeAsync(() => {
    const bundle: Bundle = { id: '1', name: 'B1', price: 10, needIds: [], contents: {} };
    basketServiceSpy.add.and.returnValue(throwError(() => new Error('Add failed')));
    
    component.add(bundle);
    
    expect(component.toast()).toBe('Add failed');
    tick(1500);
    expect(component.toast()).toBe('');
  }));
});
