import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { AdminBundlesComponent } from './admin-bundles.component';
import { BundleService, Bundle } from '../services/bundle.service';
import { NeedService, Need } from '../services/need.service';
import { of, throwError } from 'rxjs';
import { FormsModule } from '@angular/forms';

describe('AdminBundlesComponent', () => {
  let component: AdminBundlesComponent;
  let fixture: ComponentFixture<AdminBundlesComponent>;
  let bundleServiceSpy: jasmine.SpyObj<BundleService>;
  let needServiceSpy: jasmine.SpyObj<NeedService>;

  beforeEach(async () => {
    const bSpy = jasmine.createSpyObj('BundleService', ['list', 'create', 'update', 'delete']);
    const nSpy = jasmine.createSpyObj('NeedService', ['list']);

    bSpy.list.and.returnValue(of([]));
    nSpy.list.and.returnValue(of([]));

    await TestBed.configureTestingModule({
      imports: [AdminBundlesComponent, FormsModule],
      providers: [
        { provide: BundleService, useValue: bSpy },
        { provide: NeedService, useValue: nSpy }
      ]
    })
    .compileComponents();

    bundleServiceSpy = TestBed.inject(BundleService) as jasmine.SpyObj<BundleService>;
    needServiceSpy = TestBed.inject(NeedService) as jasmine.SpyObj<NeedService>;
    fixture = TestBed.createComponent(AdminBundlesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should fetch bundles and needs on init', () => {
    expect(bundleServiceSpy.list).toHaveBeenCalled();
    expect(needServiceSpy.list).toHaveBeenCalled();
  });

  it('should start create mode', () => {
    component.startCreate();
    expect(component.mode()).toBe('create');
    expect(component.editing()).toBeNull();
  });

  it('should start edit mode', () => {
    const bundle: Bundle = { id: '1', name: 'B1', needIds: [], price: 10, contents: {} };
    component.startEdit(bundle);
    expect(component.mode()).toBe('edit');
    expect(component.editing()).toEqual(bundle);
  });

  it('should cancel edit/create', () => {
    component.startCreate();
    component.cancel();
    expect(component.mode()).toBe('list');
  });

  it('should save new bundle', fakeAsync(() => {
    component.startCreate();
    component.form.set({ name: 'New Bundle', description: 'Desc', price: 10, contents: { 'Need1': 1 } });
    
    bundleServiceSpy.create.and.returnValue(of({ id: '1', name: 'New Bundle', needIds: ['Need1'], price: 10, contents: { 'Need1': 1 } }));
    
    component.save();
    
    expect(bundleServiceSpy.create).toHaveBeenCalled();
    expect(component.toast()).toContain('created successfully');
    tick(2500);
    expect(component.toast()).toBe('');
  }));

  it('should update existing bundle', fakeAsync(() => {
    const bundle: Bundle = { id: '1', name: 'B1', needIds: [], price: 10, contents: {}, description: 'Desc' };
    component.startEdit(bundle);
    component.form.set({ ...bundle, name: 'Updated Name' });
    
    bundleServiceSpy.update.and.returnValue(of({ ...bundle, name: 'Updated Name' }));
    
    component.save();
    
    expect(bundleServiceSpy.update).toHaveBeenCalled();
    expect(component.toast()).toContain('updated successfully');
    tick(2500); // Clear toast timer
  }));

  it('should validate save', () => {
    component.startCreate();
    component.form.set({ name: '' });
    component.save();
    expect(component.error()).toContain('name is required');
  });

  it('should delete bundle', () => {
    spyOn(window, 'confirm').and.returnValue(true);
    bundleServiceSpy.delete.and.returnValue(of(void 0));
    
    component.delete('1');
    
    expect(bundleServiceSpy.delete).toHaveBeenCalledWith('1');
  });

  it('should start in create mode if createOnly is true', () => {
    component.createOnly = true;
    component.ngOnInit();
    expect(component.mode()).toBe('create');
  });

  it('should handle fetch errors', () => {
    bundleServiceSpy.list.and.returnValue(throwError(() => new Error('Bundle Error')));
    needServiceSpy.list.and.returnValue(throwError(() => new Error('Need Error')));
    
    component.fetchBundles();
    component.fetchNeeds();
    
    expect(component.error()).toContain('Bundle Error');
  });

  it('should handle save error', () => {
    component.startCreate();
    component.form.set({ name: 'B', description: 'D', price: 10 });
    bundleServiceSpy.create.and.returnValue(throwError(() => new Error('Save Error')));
    
    component.save();
    expect(component.error()).toContain('Save Error');
  });

  it('should handle delete error', () => {
    spyOn(window, 'confirm').and.returnValue(true);
    bundleServiceSpy.delete.and.returnValue(throwError(() => new Error('Delete Error')));
    
    component.delete('1');
    expect(component.error()).toContain('Delete Error');
  });

  it('should not delete if not confirmed', () => {
    spyOn(window, 'confirm').and.returnValue(false);
    component.delete('1');
    expect(bundleServiceSpy.delete).not.toHaveBeenCalled();
  });

  it('should toggle content item', () => {
    component.startCreate();
    
    // Check
    component.toggleContentItem('Need1', true);
    expect(component.form().contents?.['Need1']).toBe(1);
    
    // Uncheck
    component.toggleContentItem('Need1', false);
    expect(component.form().contents?.['Need1']).toBeUndefined();
  });

  it('should set content quantity', () => {
    component.startCreate();
    component.setContentQuantity('Need1', 5);
    expect(component.form().contents?.['Need1']).toBe(5);
  });

  it('should get content quantity', () => {
    component.startCreate();
    component.setContentQuantity('Need1', 5);
    expect(component.getContentQuantity('Need1')).toBe(5);
    expect(component.getContentQuantity('Need2')).toBe(0);
  });

  it('should check if content is checked', () => {
    component.startCreate();
    component.setContentQuantity('Need1', 5);
    expect(component.isContentChecked('Need1')).toBeTrue();
    expect(component.isContentChecked('Need2')).toBeFalse();
  });

  it('should validate description and price', () => {
    component.startCreate();
    
    component.form.set({ name: 'B', description: '' });
    component.save();
    expect(component.error()).toContain('Description is required');
    
    component.form.set({ name: 'B', description: 'D', price: -1 });
    component.save();
    expect(component.error()).toContain('Price cannot be negative');
  });
});
