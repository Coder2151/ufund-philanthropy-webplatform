import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { MessageService } from './message.service';
import { AuthService } from './auth.service';

export interface Need {
  name: string;
  cost: number;
  quantity: number;
  type: string;
}

@Injectable({ providedIn: 'root' })
export class NeedService {
  constructor(
    private http: HttpClient,
    private messages: MessageService,
    private auth: AuthService
  ) {}

  list(): Observable<Need[]> {
    this.log('fetched needs');
    return this.http.get<Need[]>('/api/needs');
  }

  get(name: string): Observable<Need> {
    this.log(`fetched need name=${name}`);
    return this.http.get<Need>(`/api/needs/${encodeURIComponent(name)}`);
  }

  search(term: string): Observable<Need[]> {
    if (!term.trim()) return this.list();
    this.log(`search needs q=${term}`);
    return this.http.get<Need[]>(`/api/needs/search?q=${encodeURIComponent(term)}`);
  }

  create(need: Need): Observable<Need> {
    return this.http.post<Need>('/api/needs', need, { headers: this.auth.headersWithUser() });
  }

  update(name: string, need: Need): Observable<Need> {
    return this.http.put<Need>(`/api/needs/${encodeURIComponent(name)}`, need, { headers: this.auth.headersWithUser() });
  }

  remove(name: string): Observable<void> {
    return this.http.delete<void>(`/api/needs/${encodeURIComponent(name)}`, { headers: this.auth.headersWithUser() });
  }

  private log(msg: string) { this.messages.add(`NeedService: ${msg}`); }
}
