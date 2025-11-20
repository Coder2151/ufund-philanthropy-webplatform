/**
 * NeedService + Need model
 *
 * v1.1 — Added fields: categories, priority, neededBy.
 *        Added list() query params and a get(id) helper.
 *
 * @version 1.1
 * @author RG Stracks
 */
import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map, of, catchError, throwError, switchMap } from 'rxjs';

export type Priority = 'CRITICAL' | 'HIGH' | 'MEDIUM';

export interface Need 
{
  id: string;
  name: string;
  type?: string;
  price: number;
  quantity: number;
  categories: string[];
  priority: Priority;
  neededBy?: string | null;
  description?: string | null;
}

@Injectable({ providedIn: 'root' })
export class NeedService {
  private readonly baseUrl = '/api/needs';

  constructor(private http: HttpClient) {}

  list(opts?: { search?: string; categories?: string[]; sort?: 'priorityDesc' | 'neededByAsc' }): Observable<Need[]> 
  {
    let params = new HttpParams();
    if (opts?.search) params = params.set('search', opts.search);
    if (opts?.categories?.length) params = params.set('categories', opts.categories.join(','));
    if (opts?.sort) params = params.set('sort', opts.sort);
    return this.http.get<Need[]>(this.baseUrl, { params });
  }

  /** Temporary: fetch by id via filter until GET /api/needs/{id} exists. */
  get(id: string): Observable<Need> 
  {
    if (!id) return throwError(() => new Error('Invalid id'));
    // First try the direct resource URL
    return this.http.get<Need>(`${this.baseUrl}/${encodeURIComponent(id)}`).pipe(
      catchError(() => {
        // Fallback: query list/search and find by id or name (legacy data)
        return this.http.get<Need[]>(this.baseUrl, { params: new HttpParams().set('search', id) }).pipe(
          map(list => {
            const hit = (list ?? []).find(n => n.id === id || n.name === id);
            if (!hit) throw new Error('Need not found');
            return hit;
          })
        );
      })
    );
  }

  create(body: Need): Observable<Need> 
  {
    return this.http.post<Need>(this.baseUrl, body);
  }

  search(query: string): Observable<Need[]> {
    if (!query?.trim()) return of([]);
    return this.list({ search: query.trim() });
  }

  update(id: string, body: Need): Observable<Need> 
  {
    return this.http.put<Need>(`${this.baseUrl}/${encodeURIComponent(id)}`, body);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${encodeURIComponent(id)}`);
  }
}

