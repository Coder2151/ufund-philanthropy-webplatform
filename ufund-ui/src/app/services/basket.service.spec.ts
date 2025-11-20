import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { BasketService, BasketItem } from './basket.service';
import { AuthService } from './auth.service';

describe('BasketService', () => {
  let service: BasketService;
  let httpMock: HttpTestingController;
  let authServiceSpy: jasmine.SpyObj<AuthService>;

  beforeEach(() => {
    const spy = jasmine.createSpyObj('AuthService', ['headersWithUser']);
    spy.headersWithUser.and.returnValue({ 'X-User': 'testuser' } as any);

    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [
        BasketService,
        { provide: AuthService, useValue: spy }
      ]
    });
    service = TestBed.inject(BasketService);
    httpMock = TestBed.inject(HttpTestingController);
    authServiceSpy = TestBed.inject(AuthService) as jasmine.SpyObj<AuthService>;
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should retrieve basket items via view()', () => {
    const dummyItems: BasketItem[] = [
      { kind: 'need', id: '1', name: 'Test Need', price: 10, quantity: 1 }
    ];

    service.view().subscribe(res => {
      expect(res.items.length).toBe(1);
      expect(res.items).toEqual(dummyItems);
    });

    const req = httpMock.expectOne('/api/basket');
    expect(req.request.method).toBe('GET');
    req.flush({ items: dummyItems });
  });

  it('should add an item via add()', () => {
    const newItem: BasketItem = { kind: 'need', id: '2', name: 'New Need', price: 20, quantity: 1 };
    const updatedItems: BasketItem[] = [newItem];

    service.add(newItem).subscribe(res => {
      expect(res.items).toEqual(updatedItems);
    });

    const req = httpMock.expectOne('/api/basket');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(newItem);
    req.flush({ items: updatedItems });
  });

  it('should remove an item via remove()', () => {
    const updatedItems: BasketItem[] = [];

    service.remove(0).subscribe(res => {
      expect(res.items).toEqual(updatedItems);
    });

    const req = httpMock.expectOne('/api/basket/0');
    expect(req.request.method).toBe('DELETE');
    req.flush({ items: updatedItems });
  });

  it('should checkout via checkout()', () => {
    const checkoutResponse = {
      total: 100,
      totalQuantity: 5,
      items: [{ kind: 'need', id: '1', price: 20, qty: 5 }]
    };

    service.checkout().subscribe(res => {
      expect(res.total).toBe(100);
      expect(res.totalQuantity).toBe(5);
    });

    const req = httpMock.expectOne('/api/basket/checkout');
    expect(req.request.method).toBe('POST');
    req.flush(checkoutResponse);
  });

  it('should clear the basket via clear()', () => {
    service.clear().subscribe(res => {
      expect(res.items).toEqual([]);
    });

    const req = httpMock.expectOne('/api/basket/clear');
    expect(req.request.method).toBe('POST');
    req.flush({ items: [] });
  });
});
