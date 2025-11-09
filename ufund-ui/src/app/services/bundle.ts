/**
 * BundleService — HTTP client for bundle endpoints.
 * @version 1.0
 * @author RG Stracks
 */
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Bundle 
{
  id: string;
  name: string;
  description: string;
  price: number;
  contents: Record<string, number>;
}

@Injectable({ providedIn: 'root' })
export class BundleService 
{
  private readonly baseUrl = '/api/bundles';

  constructor(private http: HttpClient) {}

  list(): Observable<Bundle[]> 
  {
    return this.http.get<Bundle[]>(this.baseUrl);
  }

  get(id: string): Observable<Bundle> 
  {
    return this.http.get<Bundle>(`${this.baseUrl}/${encodeURIComponent(id)}`);
  }

  create(body: Bundle): Observable<Bundle> 
  {
    return this.http.post<Bundle>(this.baseUrl, body);
  }

  update(id: string, body: Bundle): Observable<Bundle> 
  {
    return this.http.put<Bundle>(`${this.baseUrl}/${encodeURIComponent(id)}`, body);
  }
  remove(id: string): Observable<void> 
  {
    return this.http.delete<void>(`${this.baseUrl}/${encodeURIComponent(id)}`);
  }
}
