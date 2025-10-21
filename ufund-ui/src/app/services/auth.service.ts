import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

export interface LoginRequest { username: string; }
export type Role = 'helper' | 'manager' | '';
export interface Identity { username: string; role: Role; }

@Injectable({ providedIn: 'root' })
export class AuthService {
  private me: Identity = { username: '', role: '' };

  constructor(private http: HttpClient) {}

  login(username: string): Observable<Identity> {
    return this.http.post<Identity>('/api/auth/login', { username } as LoginRequest)
      .pipe(tap(id => this.me = id));
  }

  logout(): Observable<void> {
    this.me = { username: '', role: '' };
    return this.http.post<void>('/api/auth/logout', {});
  }

  identity(): Identity { return this.me; }
  isLoggedIn(): boolean { return !!this.me.role; }
  isHelper(): boolean { return this.me.role === 'helper'; }
  isManager(): boolean { return this.me.role === 'manager'; }

  headersWithUser(): HttpHeaders {
    return new HttpHeaders({ 'X-User': this.me.username || '' });
  }
}
