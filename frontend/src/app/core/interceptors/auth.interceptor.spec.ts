import { TestBed } from '@angular/core/testing';
import { authInterceptor } from './auth.interceptor';
import { AuthService } from '../services/auth.service';
import { HttpRequest } from '@angular/common/http';
import { of } from 'rxjs';

describe('authInterceptor', () => {
  it('adds Authorization header when token present', (done) => {
    const token = 'tok';
    const authSpy = { getToken: () => token } as any as AuthService;
    TestBed.configureTestingModule({ providers: [{ provide: AuthService, useValue: authSpy }] });

    const req = new HttpRequest('GET', '/api/test');
    const next = (r: HttpRequest<any>) => { expect(r.headers.get('Authorization')).toBe(`Bearer ${token}`); return of(null); };

    TestBed.runInInjectionContext(() => {
      const res$ = authInterceptor(req, next as any);
      res$.subscribe(() => { done(); });
    });
  });

  it('passes through when no token', (done) => {
    const authSpy = { getToken: () => null } as any as AuthService;
    TestBed.configureTestingModule({ providers: [{ provide: AuthService, useValue: authSpy }] });

    const req = new HttpRequest('GET', '/api/test');
    const next = (r: HttpRequest<any>) => { expect(r.headers.has('Authorization')).toBeFalse(); return of(null); };

    TestBed.runInInjectionContext(() => {
      const res$ = authInterceptor(req, next as any);
      res$.subscribe(() => { done(); });
    });
  });
});
