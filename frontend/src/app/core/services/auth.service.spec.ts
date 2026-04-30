import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { AuthService } from './auth.service';
import { environment } from '../../../environments/environment';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({ imports: [HttpClientTestingModule] });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => { httpMock.verify(); localStorage.clear(); });

  it('should be created', () => { expect(service).toBeTruthy(); });

  it('isAuthenticated() returns false when no token', () => { expect(service.isAuthenticated()).toBeFalse(); });

  it('getRoles() returns empty when no token present', () => {
    localStorage.clear();
    expect(service.getRoles()).toEqual([]);
  });

  it('login() stores token and sets signal', () => {
    const fake = 'h.' + btoa(JSON.stringify({ roles: ['ROLE_ADMINISTRADOR'] })) + '.s';
    service.login({ username: 'admin', password: 'admin123' }).subscribe(res => expect(res.token).toBe(fake));

    const req = httpMock.expectOne(`${environment.apiUrl}/auth/login`);
    expect(req.request.method).toBe('POST');
    req.flush({ token: fake });

    expect(service.isAuthenticated()).toBeTrue();
    expect(service.currentUserToken()).toBe(fake);
  });

  it('logout() clears token and signal', () => {
    localStorage.setItem('jwt_token', 'tok');
    service['currentUserToken'].set('tok');

    service.logout();

    expect(service.isAuthenticated()).toBeFalse();
    expect(service.currentUserToken()).toBeNull();
  });

  it('getRoles() parses roles from token', () => {
    const token = 'p.' + btoa(JSON.stringify({ roles: ['ROLE_ADMINISTRADOR', 'ROLE_REPARTIDOR'] })) + '.s';
    localStorage.setItem('jwt_token', token);
    const roles = service.getRoles();
    expect(roles).toContain('ROLE_ADMINISTRADOR');
    expect(service.hasRole('ADMINISTRADOR' as any)).toBeTrue();
    expect(service.isAdmin()).toBeTrue();
  });

  it('getRoles() handles invalid token gracefully', () => {
    localStorage.setItem('jwt_token', 'not-a-jwt');
    expect(service.getRoles()).toEqual([]);
  });

  it('getRoles() returns empty when token has no roles field', () => {
    const token = 'p.' + btoa(JSON.stringify({})) + '.s';
    localStorage.setItem('jwt_token', token);
    expect(service.getRoles()).toEqual([]);
  });
});
