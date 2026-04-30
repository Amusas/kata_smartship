import {
  Component, OnInit, signal, computed, inject
} from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { PackageService } from '../../../core/services/package.service';
import { AuthService } from '../../../core/services/auth.service';
import { Package, PackageStatus, CreatePackageRequest } from '../../../core/models/package.model';
import { Role } from '../../../core/models/auth.model';

@Component({
  selector: 'app-board',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './board.component.html',
  styleUrls: ['./board.component.css']
})
export class BoardComponent implements OnInit {
  private packageService = inject(PackageService);
  private authService = inject(AuthService);
  private router = inject(Router);
  private fb = inject(FormBuilder);

  // ---- Signals ----
  private allPackages = signal<Package[]>([]);
  public isLoading = signal<boolean>(false);
  public errorMsg = signal<string | null>(null);
  public successMsg = signal<string | null>(null);
  public showCreateForm = signal<boolean>(false);
  public draggedPackage = signal<Package | null>(null);
  public draggingOverColumn = signal<PackageStatus | null>(null);

  // ---- Computed slices per column ----
  readonly recibidos = computed(() =>
    this.allPackages().filter(p => p.status === PackageStatus.RECIBIDO)
  );
  readonly enTransito = computed(() =>
    this.allPackages().filter(p => p.status === PackageStatus.EN_TRANSITO)
  );
  readonly entregados = computed(() =>
    this.allPackages().filter(p => p.status === PackageStatus.ENTREGADO)
  );

  // ---- Role-based UI flags ----
  readonly isAdmin = computed(() => this.authService.isAdmin());
  readonly canMovePackages = computed(() => !this.isAdmin());
  readonly adminReadOnlyMessage = 'Un administrador no puede mover paquetes entre estados. Esta acción es exclusiva del rol Repartidor.';

  // Expose enum to template
  readonly PackageStatus = PackageStatus;

  // ---- Form ----
  createForm: FormGroup = this.fb.group({
    weight: [null, [Validators.required, Validators.min(0.01)]],
    dimensions: ['', [Validators.required, Validators.pattern(/^\d+x\d+x\d+$/)]],
    recipient: ['', Validators.required]
  });

  ngOnInit(): void {
    this.loadPackages();
  }

  loadPackages(): void {
    this.isLoading.set(true);
    this.packageService.getAll().subscribe({
      next: (pkgs) => {
        this.allPackages.set(pkgs);
        this.isLoading.set(false);
      },
      error: () => {
        this.errorMsg.set('No se pudieron cargar los paquetes. Verifique la conexión.');
        this.isLoading.set(false);
      }
    });
  }

  submitCreate(): void {
    if (this.createForm.invalid) return;
    this.isLoading.set(true);
    this.errorMsg.set(null);
    const req: CreatePackageRequest = this.createForm.value;
    this.packageService.create(req).subscribe({
      next: (pkg) => {
        this.allPackages.update(prev => [pkg, ...prev]);
        this.createForm.reset();
        this.showCreateForm.set(false);
        this.flash('success', `📦 Paquete ${pkg.trackingId} registrado!`);
        this.isLoading.set(false);
      },
      error: (err) => {
        const msg = err?.error?.error ?? 'Error al crear el paquete.';
        this.errorMsg.set(msg);
        this.isLoading.set(false);
      }
    });
  }

  // ---- Drag & Drop ----
  onDragStart(event: DragEvent, pkg: Package): void {
    if (!this.canMovePackages()) {
      this.flash('error', this.adminReadOnlyMessage);
      return;
    }
    this.draggedPackage.set(pkg);
    event.dataTransfer!.effectAllowed = 'move';
  }

  onDragOver(event: DragEvent, column: PackageStatus): void {
    if (!this.canMovePackages()) return;
    event.preventDefault();
    event.dataTransfer!.dropEffect = 'move';
    this.draggingOverColumn.set(column);
  }

  onDragLeave(): void {
    this.draggingOverColumn.set(null);
  }

  onDrop(event: DragEvent, newStatus: PackageStatus): void {
    event.preventDefault();
    this.draggingOverColumn.set(null);
    if (!this.canMovePackages()) {
      this.flash('error', this.adminReadOnlyMessage);
      this.draggedPackage.set(null);
      return;
    }
    const pkg = this.draggedPackage();
    if (!pkg || pkg.status === newStatus) return;

    this.packageService.changeState(pkg.trackingId, { status: newStatus }).subscribe({
      next: (updated) => {
        this.allPackages.update(prev =>
          prev.map(p => p.trackingId === updated.trackingId ? updated : p)
        );
        this.flash('success', `✅ Estado de ${updated.trackingId} actualizado a ${updated.status}`);
      },
      error: (err) => {
        this.flash('error', this.getStateChangeErrorMessage(err));
      }
    });
    this.draggedPackage.set(null);
  }

  onDragEnd(): void {
    this.draggedPackage.set(null);
    this.draggingOverColumn.set(null);
  }

  isDragOver(col: PackageStatus): boolean {
    return this.draggingOverColumn() === col;
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  getColumnClass(status: PackageStatus): string {
    return {
      [PackageStatus.RECIBIDO]: 'col-recibido',
      [PackageStatus.EN_TRANSITO]: 'col-transito',
      [PackageStatus.ENTREGADO]: 'col-entregado'
    }[status] ?? '';
  }

  private flash(type: 'success' | 'error', msg: string): void {
    if (type === 'success') {
      this.successMsg.set(msg);
      setTimeout(() => this.successMsg.set(null), 3500);
    } else {
      this.errorMsg.set(msg);
      setTimeout(() => this.errorMsg.set(null), 4000);
    }
  }

  private getStateChangeErrorMessage(err: unknown): string {
    if (!(err instanceof HttpErrorResponse)) {
      return 'No fue posible cambiar el estado del paquete.';
    }

    if (err.status === 403) {
      return 'No tienes permisos para cambiar el estado. Solo el rol Repartidor puede mover paquetes.';
    }

    if (err.status === 401) {
      return 'Tu sesión no es válida o expiró. Inicia sesión nuevamente.';
    }

    if (err.status === 400) {
      return this.getBackendError(err) || 'Cambio de estado no permitido por reglas de negocio.';
    }

    return this.getBackendError(err) || 'No fue posible cambiar el estado del paquete.';
  }

  private getBackendError(err: HttpErrorResponse): string {
    const error = err.error;
    if (typeof error === 'string') return error;
    if (error && typeof error.error === 'string') return error.error;
    return '';
  }
}
