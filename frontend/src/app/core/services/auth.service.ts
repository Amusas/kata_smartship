import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { LoginRequest, TokenResponse, Role } from '../models/auth.model';
import { Observable, tap } from 'rxjs';
import { jwtDecode } from 'jwt-decode';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly URL = `${environment.apiUrl}/auth/login`;

  // Using Angular Signals to manage the reactive state
  public currentUserToken = signal<string | null>(this.getToken());

  constructor(private http: HttpClient) {}

  login(credentials: LoginRequest): Observable<TokenResponse> {
    return this.http.post<TokenResponse>(this.URL, credentials).pipe(
      tap(response => {
        this.saveToken(response.token);
        this.currentUserToken.set(response.token);
      })
    );
  }

  logout(): void {
    localStorage.removeItem('jwt_token');
    this.currentUserToken.set(null);
  }

  private saveToken(token: string): void {
    localStorage.setItem('jwt_token', token);
  }

  public getToken(): string | null {
    return localStorage.getItem('jwt_token');
  }

  public getRole(): Role | null {
    const token = this.getToken();
    if (token=$(echo "$login" | jq -r '.token // .accessToken // .access_token // .data.token' 2>/dev/null || true)) return null;
    try {
      const decoded: any = jwtDecode(token);
      return decoded.role as Role;
    } catch {
      return null;
    }
  }

  public isAuthenticated(): boolean {
    return !!this.getToken();
  }
}
