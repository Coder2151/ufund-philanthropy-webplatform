/**
 * BasketService  client for basket endpoints.
 * @version 1.1
 * @author CJ Refsnider
 */
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject } from 'rxjs';
import { tap } from 'rxjs/operators';
import { AuthService } from './auth.service';

export type BasketItem = { kind: 'need' | 'bundle'; id: string; name?: string; price?: number; quantity?: number };

@Injectable({ providedIn: 'root' })
export class BasketService {
  private readonly baseUrl = '/api/basket';
  private readonly state = new BehaviorSubject<{ items: BasketItem[] }>({ items: [] });
  public readonly state$ = this.state.asObservable();
  
  constructor(private http: HttpClient, private auth: AuthService) {}

  view(): Observable<{ items: BasketItem[] }> {
    const obs = this.http.get<{ items: BasketItem[] }>(this.baseUrl, { headers: this.auth.headersWithUser() });
    obs.subscribe(res => this.state.next({ items: res.items ?? [] }));
    return obs;
  }

  // add returns the updated enriched basket so callers can refresh UI
  add(item: BasketItem): Observable<{ items: BasketItem[] }> {
    return this.http.post<{ items: BasketItem[] }>(this.baseUrl, item, { headers: this.auth.headersWithUser() }).pipe(
      tap(res => this.state.next({ items: res.items ?? [] }))
    );
  }

  // remove returns the updated enriched basket
  remove(index: number): Observable<{ items: BasketItem[] }> {
    return this.http.delete<{ items: BasketItem[] }>(`${this.baseUrl}/${index}`, { headers: this.auth.headersWithUser() }).pipe(
      tap(res => this.state.next({ items: res.items ?? [] }))
    );
  }

  // checkout returns the total, total quantity, and line items
  checkout(): Observable<{ total: number; totalQuantity: number; items: Array<{ kind: string; id: string; price: number; qty?: number }> }> {
    return this.http.post<{ total: number; totalQuantity: number; items: Array<{ kind: string; id: string; price: number; qty?: number }> }>(
      `${this.baseUrl}/checkout`,
      {},
      { headers: this.auth.headersWithUser() }
    );
  }
  
  clear(): Observable<{ items: BasketItem[] }> {
    return this.http.post<{ items: BasketItem[] }>(`${this.baseUrl}/clear`, {}, { headers: this.auth.headersWithUser() }).pipe(
      tap(res => this.state.next({ items: res.items ?? [] }))
    );
  }
}
