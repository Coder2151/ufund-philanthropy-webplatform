import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { BundleService, Bundle } from './bundle.service';
import { AuthService } from './auth.service';

describe('BundleService', () => {
  let service: BundleService;
  let httpMock: HttpTestingController;
  let authServiceSpy: jasmine.SpyObj<AuthService>;

  beforeEach(() => {
    const spy = jasmine.createSpyObj('AuthService', ['headersWithUser']);
    spy.headersWithUser.and.returnValue({ 'X-User': 'testuser' } as any);

    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [
        BundleService,
        { provide: AuthService, useValue: spy }
      ]
    });
    service = TestBed.inject(BundleService);
    httpMock = TestBed.inject(HttpTestingController);
    authServiceSpy = TestBed.inject(AuthService) as jasmine.SpyObj<AuthService>;
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should list bundles', () => {
    const dummyBundles: Bundle[] = [
      { id: '1', name: 'Bundle 1', needIds: [], price: 10, contents: {} }
    ];

    service.list().subscribe(bundles => {
      expect(bundles.length).toBe(1);
      expect(bundles).toEqual(dummyBundles);
    });

    const req = httpMock.expectOne('/api/bundles');
    expect(req.request.method).toBe('GET');
    req.flush(dummyBundles);
  });

  it('should get a bundle by id', () => {
    const dummyBundle: Bundle = { id: '1', name: 'Bundle 1', needIds: [], price: 10, contents: {} };

    service.get('1').subscribe(bundle => {
      expect(bundle).toEqual(dummyBundle);
    });

    const req = httpMock.expectOne('/api/bundles/1');
    expect(req.request.method).toBe('GET');
    req.flush(dummyBundle);
  });

  it('should create a bundle', () => {
    const newBundle: Bundle = { id: '2', name: 'New Bundle', needIds: [], price: 20, contents: {} };

    service.create(newBundle).subscribe(bundle => {
      expect(bundle).toEqual(newBundle);
    });

    const req = httpMock.expectOne('/api/bundles');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(newBundle);
    req.flush(newBundle);
  });

  it('should update a bundle', () => {
    const updatedBundle: Bundle = { id: '1', name: 'Updated Bundle', needIds: [], price: 15, contents: {} };

    service.update('1', updatedBundle).subscribe(bundle => {
      expect(bundle).toEqual(updatedBundle);
    });

    const req = httpMock.expectOne('/api/bundles/1');
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual(updatedBundle);
    req.flush(updatedBundle);
  });

  it('should delete a bundle', () => {
    service.delete('1').subscribe(res => {
      expect(res).toBeNull();
    });

    const req = httpMock.expectOne('/api/bundles/1');
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });
});
