import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { LoginRequest, TokenResponse, Role } from '../models/auth.model';
import { Observable, tap } from 'rxjs';
import { jwtDecode } from 'jwt-decode';

/**
 * Service responsible for authentication state management using Angular Signals.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly loginUrl = `${environment.apiUrl}/auth/login`;

  /** Reactive signal holding the current JWT token */
  public readonly currentUserToken = signal<string | null>(this.getToken());

  constructor(private http: HttpClient) { }

  login(credentials: LoginRequest): Observable<TokenResponse> {
    return this.http.post<TokenResponse>(this.loginUrl, credentials).pipe(
      tap(response => {
        localStorage.setItem('jwt_token', response.token);
        this.currentUserToken.set(response.token);
      })
    );
  }

  logout(): void {
    localStorage.removeItem('jwt_token');
    this.currentUserToken.set(null);
  }

  getToken(): string | null {
    return localStorage.getItem('jwt_token');
  }

  isAuthenticated(): boolean {
    return !!this.getToken();
  }

  getRoles(): string[] {
    const token = this.getToken();
    if (!token) return [];
    try {
      const decoded: any = jwtDecode(token);
      return decoded.roles ?? [];
    } catch {
      return [];
    }
  }

  hasRole(role: Role): boolean {
    return this.getRoles().includes(`ROLE_${role}`);
  }

  isAdmin(): boolean {
    return this.hasRole(Role.ADMINISTRADOR);
  }
}
