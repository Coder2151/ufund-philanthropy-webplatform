/**
 * BasketService  client for basket endpoints.
 * @version 1.1
 * @author CJ Refsnider
 */
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export type BasketItem = { kind: 'need' | 'bundle'; id: string; name?: string; price?: number; quantity?: number };

@Injectable({ providedIn: 'root' })
export class BasketService {
  private readonly baseUrl = '/api/basket';
  constructor(private http: HttpClient) {}

  view(): Observable<{ items: BasketItem[] }> {
    return this.http.get<{ items: BasketItem[] }>(this.baseUrl);
  }

  add(item: BasketItem): Observable<void> {
    return this.http.post<void>(this.baseUrl, item);
  }

  remove(index: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${index}`);
  }

  checkout(): Observable<{ total: number; items: Array<{ kind: string; id: string; price: number }> }> {
    return this.http.post<{ total: number; items: Array<{ kind: string; id: string; price: number }> }>(
      `${this.baseUrl}/checkout`,
      {}
    );
  }

  clear(): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/clear`, {});
  }
}
