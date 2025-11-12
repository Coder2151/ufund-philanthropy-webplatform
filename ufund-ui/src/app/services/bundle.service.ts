import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';

export interface Bundle {
  id: string;
  name: string;
  needIds: string[];
  description?: string;
  imageUrl?: string;
  price: number;
  contents: { [key: string]: number };
}

@Injectable({
  providedIn: 'root'
})
export class BundleService {
  private apiUrl = '/api/bundles';

  constructor(private http: HttpClient, private auth: AuthService) { }

  list(): Observable<Bundle[]> {
    return this.http.get<Bundle[]>(this.apiUrl);
  }

  get(id: string): Observable<Bundle> {
    return this.http.get<Bundle>(`${this.apiUrl}/${id}`);
  }

  create(bundle: Bundle): Observable<Bundle> {
    return this.http.post<Bundle>(this.apiUrl, bundle, { headers: this.auth.headersWithUser() });
  }

  update(id: string, bundle: Bundle): Observable<Bundle> {
    return this.http.put<Bundle>(`${this.apiUrl}/${id}`, bundle, { headers: this.auth.headersWithUser() });
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`, { headers: this.auth.headersWithUser() });
  }
}