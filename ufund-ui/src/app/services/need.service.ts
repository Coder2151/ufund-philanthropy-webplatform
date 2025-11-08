/**
 * NeedService + Need model
 *
 * v1.1 — Added fields: categories, priority, neededBy.
 *        Added query params for list(): search, categories, sort.
 *
 * NOTE: This file replaces the previous service. If you had extra methods,
 *       paste them back in below while keeping the updated model and list().
 *
 * 
 * @author RG Stracks
 * @updated RG Stracks
 * @version 1.1
 */
import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

// ----- Model -----
export type Priority = 'CRITICAL' | 'HIGH' | 'MEDIUM';

export interface Need
{
  id: string;
  name: string;
  type?: string;              // legacy single label (optional)
  price: number;
  quantity: number;

  // New fields (Sprint 3):
  categories: string[];       // never null in UI
  priority: Priority;         // default MEDIUM if unset
  neededBy?: string | null;   // ISO yyyy-MM-dd or null
}

// ----- Service -----
@Injectable({ providedIn: 'root' })
export class NeedService 
{
  private readonly baseUrl = '/api/needs';

  constructor(private http: HttpClient) {}

  /**
   * List needs with optional search, category filter, and sort.
   * sort: "priorityDesc" (default) | "neededByAsc"
   */
  list(opts?: { search?: string; categories?: string[]; sort?: 'priorityDesc' | 'neededByAsc' }): Observable<Need[]> 
  {
    let params = new HttpParams();
    if (opts?.search) params = params.set('search', opts.search);
    if (opts?.categories?.length) params = params.set('categories', opts.categories.join(','));
    if (opts?.sort) params = params.set('sort', opts.sort);
    return this.http.get<Need[]>(this.baseUrl, { params });
  }

  /** Create a new need. */
  create(body: Need): Observable<Need>
  {
    return this.http.post<Need>(this.baseUrl, body);
  }

  /** Update or upsert a need by id. */
  update(id: string, body: Need): Observable<Need> 
  {
    return this.http.put<Need>(`${this.baseUrl}/${encodeURIComponent(id)}`, body);
  }
}
