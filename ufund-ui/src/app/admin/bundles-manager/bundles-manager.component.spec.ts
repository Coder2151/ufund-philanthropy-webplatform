import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { BundlesManagerComponent } from './bundles-manager.component';
import { BundleService, Bundle } from '../../services/bundle.service';
import { ReactiveFormsModule } from '@angular/forms';
import { of, throwError } from 'rxjs';

describe('BundlesManagerComponent', () => {
  let component: BundlesManagerComponent;
  let fixture: ComponentFixture<BundlesManagerComponent>;
  let bundleServiceSpy: jasmine.SpyObj<BundleService>;

  beforeEach(async () => {
    const spy = jasmine.createSpyObj('BundleService', ['list', 'create', 'update', 'delete']);
    spy.list.and.returnValue(of([]));

    await TestBed.configureTestingModule({
      imports: [BundlesManagerComponent, ReactiveFormsModule],
      providers: [{ provide: BundleService, useValue: spy }]
    })
    .compileComponents();

    bundleServiceSpy = TestBed.inject(BundleService) as jasmine.SpyObj<BundleService>;
    fixture = TestBed.createComponent(BundlesManagerComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load bundles on init', () => {
    expect(bundleServiceSpy.list).toHaveBeenCalled();
  });

  it('should start create mode', () => {
    component.startCreate();
    expect(component.editing()).toBeTrue();
    expect(component.form.value.id).toBe('');
  });

  it('should start edit mode and parse contents', () => {
    const bundle: Bundle = { 
      id: '1', name: 'B1', price: 10, needIds: [], 
      contents: { 'ItemA': 2, 'ItemB': 1 } 
    };
    component.startEdit(bundle);
    expect(component.editing()).toBeTrue();
    expect(component.form.value.id).toBe('1');
    expect(component.form.value.contentsText).toContain('ItemA=2');
    expect(component.form.value.contentsText).toContain('ItemB=1');
  });

  it('should cancel edit', () => {
    component.startCreate();
    component.cancel();
    expect(component.editing()).toBeFalse();
  });

  it('should save new bundle', () => {
    component.startCreate();
    component.form.setValue({
      id: 'new', name: 'New', description: 'Desc', price: 10, contentsText: 'A=1'
    });
    
    bundleServiceSpy.create.and.returnValue(of({ id: 'new', name: 'New', price: 10, needIds: ['A'], contents: {'A': 1} }));
    
    component.save();
    
    expect(bundleServiceSpy.create).toHaveBeenCalled();
    expect(component.editing()).toBeFalse();
  });

  it('should update existing bundle', () => {
    const bundle: Bundle = { id: '1', name: 'B1', price: 10, needIds: [], contents: {} };
    component.bundles.set([bundle]);
    
    component.startEdit(bundle);
    component.form.patchValue({ name: 'Updated' });
    
    bundleServiceSpy.update.and.returnValue(of({ ...bundle, name: 'Updated' }));
    
    component.save();
    
    expect(bundleServiceSpy.update).toHaveBeenCalled();
    expect(component.editing()).toBeFalse();
  });

  it('should handle save error', () => {
    component.startCreate();
    component.form.setValue({
      id: 'new', name: 'New', description: 'Desc', price: 10, contentsText: 'A=1'
    });
    bundleServiceSpy.create.and.returnValue(throwError(() => new Error('Save failed')));
    
    component.save();
    
    expect(component.error()).toBe('Save failed');
  });

  it('should delete bundle', () => {
    spyOn(window, 'confirm').and.returnValue(true);
    const bundle: Bundle = { id: '1', name: 'B1', price: 10, needIds: [], contents: {} };
    bundleServiceSpy.delete.and.returnValue(of(void 0));
    
    component.remove(bundle);
    
    expect(bundleServiceSpy.delete).toHaveBeenCalledWith('1');
  });

  it('should not delete if not confirmed', () => {
    spyOn(window, 'confirm').and.returnValue(false);
    const bundle: Bundle = { id: '1', name: 'B1', price: 10, needIds: [], contents: {} };
    
    component.remove(bundle);
    
    expect(bundleServiceSpy.delete).not.toHaveBeenCalled();
  });

  it('should handle delete error', () => {
    spyOn(window, 'confirm').and.returnValue(true);
    const bundle: Bundle = { id: '1', name: 'B1', price: 10, needIds: [], contents: {} };
    bundleServiceSpy.delete.and.returnValue(throwError(() => new Error('Delete failed')));
    
    component.remove(bundle);
    
    expect(component.error()).toBe('Delete failed');
  });

  it('should parse contents correctly', () => {
    component.startCreate();
    component.form.setValue({
      id: '1', name: 'N', description: 'D', price: 10,
      contentsText: ' A = 2 , B= 3, C=invalid '
    });
    
    bundleServiceSpy.create.and.callFake(b => of(b));
    component.save();
    
    const args = bundleServiceSpy.create.calls.mostRecent().args[0];
    expect(args.contents).toEqual({ 'A': 2, 'B': 3 });
  });

  it('should not save invalid form', () => {
    component.startCreate();
    component.form.setValue({
      id: '', name: '', description: '', price: -1, contentsText: ''
    });
    component.save();
    expect(bundleServiceSpy.create).not.toHaveBeenCalled();
  });
});
