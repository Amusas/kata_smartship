import { Component, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);

  loginForm: FormGroup = this.fb.group({
    username: ['', [Validators.required]],
    password: ['', [Validators.required]]
  });

  errorMsg = signal<string | null>(null);
  isLoading = signal<boolean>(false);

  onSubmit() {
    if (this.loginForm.valid) {
      this.isLoading.set(true);
      this.errorMsg.set(null);
      this.authService.login(this.loginForm.value).subscribe({
        next: () => {
          this.router.navigate(['/board']);
        },
        error: (err) => {
          this.isLoading.set(false);
          this.errorMsg.set(this.getLoginErrorMessage(err));
        }
      });
    }
  }

  private getLoginErrorMessage(err: unknown): string {
    if (!(err instanceof HttpErrorResponse)) {
      return 'No se pudo iniciar sesión. Intenta nuevamente.';
    }

    if (err.status === 0) {
      return 'No hay conexión con el servidor. Verifica que el backend esté disponible.';
    }

    if (err.status === 400) {
      return this.getValidationError(err) ?? 'Completa usuario y contraseña para iniciar sesión.';
    }

    if (err.status === 404) {
      return 'El usuario ingresado no existe.';
    }

    if (err.status === 401) {
      const backendMessage = this.getBackendError(err).toLowerCase();
      if (backendMessage.includes('password') || backendMessage.includes('contraseña')) {
        return 'La contraseña ingresada es incorrecta.';
      }
      if (backendMessage.includes('user') || backendMessage.includes('username') || backendMessage.includes('usuario')) {
        return 'El usuario ingresado no existe.';
      }
      return 'El usuario o la contraseña no coinciden.';
    }

    if (err.status >= 500) {
      return 'El servidor tuvo un problema. Intenta nuevamente en unos minutos.';
    }

    return this.getBackendError(err) || 'No se pudo iniciar sesión. Intenta nuevamente.';
  }

  private getBackendError(err: HttpErrorResponse): string {
    const error = err.error;
    if (typeof error === 'string') return error;
    if (error && typeof error.error === 'string') return error.error;
    return '';
  }

  private getValidationError(err: HttpErrorResponse): string | null {
    const error = err.error;
    if (!error || typeof error !== 'object') return null;

    const fieldLabels: Record<string, string> = {
      username: 'usuario',
      password: 'contraseña'
    };

    const [field, message] = Object.entries(error)[0] ?? [];
    if (!field || typeof message !== 'string') return null;

    return `${fieldLabels[field] ?? field}: ${message}`;
  }
}
