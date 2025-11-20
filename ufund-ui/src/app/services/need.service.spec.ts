import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { NeedService, Need } from './need.service';

describe('NeedService', () => {
  let service: NeedService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [NeedService]
    });
    service = TestBed.inject(NeedService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should list needs', () => {
    const dummyNeeds: Need[] = [
      { id: '1', name: 'Need 1', price: 10, quantity: 5, categories: [], priority: 'MEDIUM' }
    ];

    service.list().subscribe(needs => {
      expect(needs.length).toBe(1);
      expect(needs).toEqual(dummyNeeds);
    });

    const req = httpMock.expectOne(req => req.url === '/api/needs' && req.method === 'GET');
    req.flush(dummyNeeds);
  });

  it('should list needs with search params', () => {
    service.list({ search: 'test', categories: ['cat1'], sort: 'priorityDesc' }).subscribe();

    const req = httpMock.expectOne(req => 
      req.url === '/api/needs' && 
      req.params.get('search') === 'test' &&
      req.params.get('categories') === 'cat1' &&
      req.params.get('sort') === 'priorityDesc'
    );
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('should get a need by id', () => {
    const dummyNeed: Need = { id: '1', name: 'Need 1', price: 10, quantity: 5, categories: [], priority: 'MEDIUM' };

    service.get('1').subscribe(need => {
      expect(need).toEqual(dummyNeed);
    });

    const req = httpMock.expectOne('/api/needs/1');
    expect(req.request.method).toBe('GET');
    req.flush(dummyNeed);
  });

  it('should create a need', () => {
    const newNeed: Need = { id: '2', name: 'New Need', price: 20, quantity: 10, categories: [], priority: 'HIGH' };

    service.create(newNeed).subscribe(need => {
      expect(need).toEqual(newNeed);
    });

    const req = httpMock.expectOne('/api/needs');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(newNeed);
    req.flush(newNeed);
  });

  it('should update a need', () => {
    const updatedNeed: Need = { id: '1', name: 'Updated Need', price: 15, quantity: 5, categories: [], priority: 'LOW' as any };

    service.update('1', updatedNeed).subscribe(need => {
      expect(need).toEqual(updatedNeed);
    });

    const req = httpMock.expectOne('/api/needs/1');
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual(updatedNeed);
    req.flush(updatedNeed);
  });

  it('should delete a need', () => {
    service.delete('1').subscribe(res => {
      expect(res).toBeNull(); // or undefined depending on void return
    });

    const req = httpMock.expectOne('/api/needs/1');
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });

  it('should search needs', () => {
    service.search('query').subscribe();
    const req = httpMock.expectOne(req => req.url === '/api/needs' && req.params.get('search') === 'query');
    req.flush([]);
  });
  
  it('should return empty array on empty search', () => {
      service.search('').subscribe(res => {
          expect(res).toEqual([]);
      });
      httpMock.expectNone('/api/needs');
  });

  it('should fallback to search if get by id fails', () => {
    const dummyNeed: Need = { id: '1', name: 'Need 1', price: 10, quantity: 5, categories: [], priority: 'MEDIUM' };

    service.get('1').subscribe(need => {
      expect(need).toEqual(dummyNeed);
    });

    const req1 = httpMock.expectOne('/api/needs/1');
    req1.flush('Not Found', { status: 404, statusText: 'Not Found' });

    const req2 = httpMock.expectOne(req => req.url === '/api/needs' && req.params.get('search') === '1');
    req2.flush([dummyNeed]);
  });

  it('should return empty array if search query is empty', () => {
    service.search('   ').subscribe(needs => {
      expect(needs.length).toBe(0);
    });
    httpMock.expectNone('/api/needs');
  });
});
