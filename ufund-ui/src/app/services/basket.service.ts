import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';

export interface BasketItem { name: string; quantity: number; }
export interface Basket { username: string; items: BasketItem[]; }

@Injectable({ providedIn: 'root' })
export class BasketService {
  constructor(private http: HttpClient, private auth: AuthService) {}

  get(): Observable<Basket> {
    return this.http.get<Basket>('/api/basket', { headers: this.auth.headersWithUser() });
  }
  add(name: string, qty = 1): Observable<Basket> {
    return this.http.post<Basket>(`/api/basket/${encodeURIComponent(name)}?qty=${qty}`, {}, { headers: this.auth.headersWithUser() });
  }
  remove(name: string, qty?: number): Observable<Basket> {
    const qs = qty ? `?qty=${qty}` : '';
    return this.http.delete<Basket>(`/api/basket/${encodeURIComponent(name)}${qs}`, { headers: this.auth.headersWithUser() });
  }
  checkout(): Observable<Basket> {
    return this.http.post<Basket>('/api/basket/checkout', {}, { headers: this.auth.headersWithUser() });
  }
}
