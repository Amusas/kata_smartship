import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { LoginComponent } from './login.component';
import { AuthService } from '../../../core/services/auth.service';
import { of, throwError } from 'rxjs';

describe('LoginComponent', () => {
  let component: LoginComponent;
  let fixture: any;
  let authServiceSpy: jasmine.SpyObj<AuthService>;
  let routerSpy: jasmine.SpyObj<Router>;

  beforeEach(async () => {
    authServiceSpy = jasmine.createSpyObj('AuthService', ['login', 'logout', 'isAuthenticated']);
    routerSpy = jasmine.createSpyObj('Router', ['navigate']);

    await TestBed.configureTestingModule({
      imports: [LoginComponent, ReactiveFormsModule],
      providers: [
        { provide: AuthService, useValue: authServiceSpy },
        { provide: Router, useValue: routerSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(LoginComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => { expect(component).toBeTruthy(); });

  it('form is invalid when empty', () => {
    expect(component.loginForm.invalid).toBeTrue();
  });

  it('form is valid with credentials', () => {
    component.loginForm.setValue({ username: 'admin', password: 'admin123' });
    expect(component.loginForm.valid).toBeTrue();
  });

  it('onSubmit() does nothing if form invalid', () => {
    component.onSubmit();
    expect(authServiceSpy.login).not.toHaveBeenCalled();
  });

  it('onSubmit() calls authService.login on valid form', () => {
    authServiceSpy.login.and.returnValue(of({ token: 'tok' }));
    component.loginForm.setValue({ username: 'admin', password: 'admin123' });
    component.onSubmit();
    expect(authServiceSpy.login).toHaveBeenCalledWith({ username: 'admin', password: 'admin123' });
    expect(routerSpy.navigate).toHaveBeenCalledWith(['/board']);
  });

  it('onSubmit() shows a concrete message when password is wrong', () => {
    authServiceSpy.login.and.returnValue(throwError(() => new HttpErrorResponse({
      status: 401,
      error: { error: 'Invalid password' }
    })));
    component.loginForm.setValue({ username: 'admin', password: 'wrong' });

    component.onSubmit();

    expect(component.errorMsg()).toBe('La contraseña ingresada es incorrecta.');
  });

  it('onSubmit() shows a concrete message when user does not exist', () => {
    authServiceSpy.login.and.returnValue(throwError(() => new HttpErrorResponse({
      status: 404,
      error: { error: 'User not found' }
    })));
    component.loginForm.setValue({ username: 'missing', password: 'admin123' });

    component.onSubmit();

    expect(component.errorMsg()).toBe('El usuario ingresado no existe.');
  });

  it('onSubmit() maps Spanish password-related 401 messages to invalid password', () => {
    authServiceSpy.login.and.returnValue(throwError(() => new HttpErrorResponse({
      status: 401,
      error: { error: 'Contraseña inválida.' }
    })));
    component.loginForm.setValue({ username: 'admin', password: 'wrong' });

    component.onSubmit();

    expect(component.errorMsg()).toBe('La contraseña ingresada es incorrecta.');
  });

  it('onSubmit() maps Spanish username-related 401 messages to unknown user', () => {
    authServiceSpy.login.and.returnValue(throwError(() => new HttpErrorResponse({
      status: 401,
      error: { error: 'Usuario no encontrado.' }
    })));
    component.loginForm.setValue({ username: 'missing', password: 'admin123' });

    component.onSubmit();

    expect(component.errorMsg()).toBe('El usuario ingresado no existe.');
  });

  it('onSubmit() shows a connection message when backend is unavailable', () => {
    authServiceSpy.login.and.returnValue(throwError(() => new HttpErrorResponse({ status: 0 })));
    component.loginForm.setValue({ username: 'admin', password: 'admin123' });

    component.onSubmit();

    expect(component.errorMsg()).toBe('No hay conexión con el servidor. Verifica que el backend esté disponible.');
  });

  it('onSubmit() shows validation details when backend returns field errors', () => {
    authServiceSpy.login.and.returnValue(throwError(() => new HttpErrorResponse({
      status: 400,
      error: { username: 'Username is required' }
    })));
    component.loginForm.setValue({ username: 'admin', password: 'admin123' });

    component.onSubmit();

    expect(component.errorMsg()).toBe('usuario: Username is required');
  });

  it('onSubmit() shows a fallback validation message for malformed 400 errors', () => {
    authServiceSpy.login.and.returnValue(throwError(() => new HttpErrorResponse({
      status: 400,
      error: 'Bad request'
    })));
    component.loginForm.setValue({ username: 'admin', password: 'admin123' });

    component.onSubmit();

    expect(component.errorMsg()).toBe('Completa usuario y contraseña para iniciar sesión.');
  });

  it('onSubmit() maps username-related 401 messages to unknown user', () => {
    authServiceSpy.login.and.returnValue(throwError(() => new HttpErrorResponse({
      status: 401,
      error: { error: 'Invalid username' }
    })));
    component.loginForm.setValue({ username: 'missing', password: 'admin123' });

    component.onSubmit();

    expect(component.errorMsg()).toBe('El usuario ingresado no existe.');
  });

  it('onSubmit() shows a generic credentials message for unknown 401 errors', () => {
    authServiceSpy.login.and.returnValue(throwError(() => new HttpErrorResponse({
      status: 401,
      error: { error: 'Unauthorized' }
    })));
    component.loginForm.setValue({ username: 'admin', password: 'bad' });

    component.onSubmit();

    expect(component.errorMsg()).toBe('El usuario o la contraseña no coinciden.');
  });

  it('onSubmit() shows server error message on 500 responses', () => {
    authServiceSpy.login.and.returnValue(throwError(() => new HttpErrorResponse({ status: 500 })));
    component.loginForm.setValue({ username: 'admin', password: 'admin123' });

    component.onSubmit();

    expect(component.errorMsg()).toBe('El servidor tuvo un problema. Intenta nuevamente en unos minutos.');
  });

  it('onSubmit() uses backend text for unexpected HTTP errors', () => {
    authServiceSpy.login.and.returnValue(throwError(() => new HttpErrorResponse({
      status: 418,
      error: 'Servicio no disponible para esta solicitud.'
    })));
    component.loginForm.setValue({ username: 'admin', password: 'admin123' });

    component.onSubmit();

    expect(component.errorMsg()).toBe('Servicio no disponible para esta solicitud.');
  });

  it('onSubmit() shows fallback message for non HTTP errors', () => {
    authServiceSpy.login.and.returnValue(throwError(() => new Error('Unexpected')));
    component.loginForm.setValue({ username: 'admin', password: 'admin123' });

    component.onSubmit();

    expect(component.errorMsg()).toBe('No se pudo iniciar sesión. Intenta nuevamente.');
  });
});
