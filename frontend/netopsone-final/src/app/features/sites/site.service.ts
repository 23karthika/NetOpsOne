import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Site, SiteRequest } from '../../core/models/site.model';

@Injectable({ providedIn: 'root' })
export class SiteService {
  private http = inject(HttpClient);
  private base = `${environment.apiUrl}/sites`;

  list(): Observable<Site[]> {
    return this.http.get<any>(this.base).pipe(
      map(res => res?.data ?? res)
    );
  }

  get(id: number): Observable<Site> {
    return this.http.get<any>(`${this.base}/${id}`).pipe(
      map(res => res?.data ?? res)
    );
  }

  create(body: SiteRequest): Observable<Site> {
    return this.http.post<any>(this.base, body).pipe(
      map(res => res?.data ?? res)
    );
  }

  update(id: number, body: Partial<SiteRequest>): Observable<Site> {
    return this.http.put<any>(`${this.base}/${id}`, body).pipe(
      map(res => res?.data ?? res)
    );
  }
}