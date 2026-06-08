import { HttpClient } from '@angular/common/http';
import { Injectable, computed, signal, inject } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ForgotPasswordRequest, LoginRequest, UserRequest, UserRole } from '../models/user.model';

interface JwtPayload {
  sub:  string;
  role: UserRole;
  iat:  number;
  exp:  number;
}

const TOKEN_KEY = 'netops.jwt';

@Injectable({ providedIn: 'root' })
export class AuthService {

  private http = inject(HttpClient);

  readonly token = signal<string | null>(localStorage.getItem(TOKEN_KEY));

  readonly payload = computed<JwtPayload | null>(() => {
    const jwt = this.token();
    if (!jwt) return null;
    const parts = jwt.split('.');
    if (parts.length !== 3) return null;
    try {
      const json = atob(parts[1].replace(/-/g, '+').replace(/_/g, '/'));
      return JSON.parse(json) as JwtPayload;
    } catch {
      return null;
    }
  });

  readonly isLoggedIn = computed(() => {
    const p = this.payload();
    if (!p) return false;
    return Date.now() / 1000 < p.exp;
  });

  readonly email = computed(() => this.payload()?.sub  ?? null);
  readonly role  = computed(() => this.payload()?.role ?? null);

  login(body: LoginRequest): Observable<string> {
    localStorage.removeItem(TOKEN_KEY);
    this.token.set(null);
    return this.http
      .post(`${environment.apiUrl}/login`, body, { responseType: 'text' })
      .pipe(tap((jwt) => {
        localStorage.setItem(TOKEN_KEY, jwt);
        this.token.set(jwt);
      }));
  }

  signup(body: UserRequest): Observable<string> {
    return this.http.post(
      `${environment.apiUrl}/signup`, body, { responseType: 'text' }
    );
  }

  forgotPassword(body: ForgotPasswordRequest): Observable<string> {
    return this.http.post(
      `${environment.apiUrl}/forgot-password`, body, { responseType: 'text' }
    );
  }

  updateProfile(email: string, body: Partial<UserRequest>): Observable<string> {
    const url = `${environment.apiUrl}/update-profile?email=${encodeURIComponent(email)}`;
    return this.http.put(url, body, { responseType: 'text' });
  }

  logout(): void {
    localStorage.removeItem(TOKEN_KEY);
    this.token.set(null);
  }

  hasRole(...roles: UserRole[]): boolean {
    const currentRole = this.role();
    if (!currentRole) return false;
    return roles.includes(currentRole);
  }
}