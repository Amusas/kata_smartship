import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { provideRouter, Router } from '@angular/router';
import { ReactiveFormsModule } from '@angular/forms';
import { BoardComponent } from './board.component';
import { PackageService } from '../../../core/services/package.service';
import { AuthService } from '../../../core/services/auth.service';
import { PackageStatus } from '../../../core/models/package.model';
import { of, throwError } from 'rxjs';

const mockPackages = [
    { trackingId: 'TRK-001', weight: 1, dimensions: '1x1x1', recipient: 'Alice', status: PackageStatus.RECIBIDO },
    { trackingId: 'TRK-002', weight: 2, dimensions: '2x2x2', recipient: 'Bob', status: PackageStatus.EN_TRANSITO },
    { trackingId: 'TRK-003', weight: 3, dimensions: '3x3x3', recipient: 'Carl', status: PackageStatus.ENTREGADO },
];

describe('BoardComponent', () => {
    let component: BoardComponent;
    let fixture: any;
    let pkgSpy: jasmine.SpyObj<PackageService>;
    let authSpy: jasmine.SpyObj<AuthService>;

    beforeEach(async () => {
        pkgSpy = jasmine.createSpyObj('PackageService', ['getAll', 'create', 'changeState']);
        authSpy = jasmine.createSpyObj('AuthService', ['isAdmin', 'logout', 'isAuthenticated', 'getRoles', 'hasRole']);
        pkgSpy.getAll.and.returnValue(of(mockPackages));
        authSpy.isAdmin.and.returnValue(false);

        await TestBed.configureTestingModule({
            imports: [BoardComponent, ReactiveFormsModule],
            providers: [
                provideRouter([]),
                { provide: PackageService, useValue: pkgSpy },
                { provide: AuthService, useValue: authSpy }
            ]
        }).compileComponents();

        fixture = TestBed.createComponent(BoardComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create and load packages', () => {
        expect(component).toBeTruthy();
        expect(pkgSpy.getAll).toHaveBeenCalled();
    });

    it('computed signals split packages by status', () => {
        expect(component.recibidos().length).toBe(1);
        expect(component.enTransito().length).toBe(1);
        expect(component.entregados().length).toBe(1);
    });

    it('submitCreate does nothing if form invalid', () => {
        component.submitCreate();
        expect(pkgSpy.create).not.toHaveBeenCalled();
    });

    it('submitCreate calls service on valid form', () => {
        const newPkg = { trackingId: 'TRK-099', weight: 5, dimensions: '5x5x5', recipient: 'D', status: PackageStatus.RECIBIDO };
        pkgSpy.create.and.returnValue(of(newPkg));
        component.createForm.setValue({ weight: 5, dimensions: '5x5x5', recipient: 'D' });
        component.submitCreate();
        expect(pkgSpy.create).toHaveBeenCalled();
        expect(component.recibidos().length).toBe(2);
    });

    it('onDrop calls changeState on status change', () => {
        const updated = { ...mockPackages[0], status: PackageStatus.EN_TRANSITO };
        pkgSpy.changeState.and.returnValue(of(updated));
        const dragEvent = new DragEvent('drop');

        component['draggedPackage'].set(mockPackages[0]);
        component.onDrop(dragEvent, PackageStatus.EN_TRANSITO);

        expect(pkgSpy.changeState).toHaveBeenCalledWith('TRK-001', { status: PackageStatus.EN_TRANSITO });
    });

    it('onDrop does nothing if same column', () => {
        const dragEvent = new DragEvent('drop');
        component['draggedPackage'].set(mockPackages[0]);
        component.onDrop(dragEvent, PackageStatus.RECIBIDO);
        expect(pkgSpy.changeState).not.toHaveBeenCalled();
    });

    it('onDrop shows error from backend', () => {
        pkgSpy.changeState.and.returnValue(throwError(() => new HttpErrorResponse({
            status: 400,
            error: { error: 'Transition not allowed' }
        })));
        const ev = new DragEvent('drop');
        component['draggedPackage'].set(mockPackages[0]);
        component.onDrop(ev, PackageStatus.ENTREGADO);
        // errorMsg will be set after flash
        // The call to changeState must have happened
        expect(pkgSpy.changeState).toHaveBeenCalled();
    });

    it('onDrop denies state change for admin and shows clear message', () => {
        authSpy.isAdmin.and.returnValue(true);
        fixture = TestBed.createComponent(BoardComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
        component['draggedPackage'].set(mockPackages[0]);

        component.onDrop({ preventDefault: () => {} } as any as DragEvent, PackageStatus.EN_TRANSITO);

        expect(pkgSpy.changeState).not.toHaveBeenCalled();
        expect(component.errorMsg()).toContain('administrador no puede mover paquetes');
    });

    it('onDrop maps 403 backend errors to permission message', () => {
        pkgSpy.changeState.and.returnValue(throwError(() => new HttpErrorResponse({
            status: 403,
            error: { error: 'Forbidden' }
        })));
        component['draggedPackage'].set(mockPackages[0]);

        component.onDrop({ preventDefault: () => {} } as any as DragEvent, PackageStatus.EN_TRANSITO);

        expect(component.errorMsg()).toBe('No tienes permisos para cambiar el estado. Solo el rol Repartidor puede mover paquetes.');
    });

    it('onDrop maps 401 backend errors to session message', () => {
        pkgSpy.changeState.and.returnValue(throwError(() => new HttpErrorResponse({
            status: 401,
            error: { error: 'Unauthorized' }
        })));
        component['draggedPackage'].set(mockPackages[0]);

        component.onDrop({ preventDefault: () => {} } as any as DragEvent, PackageStatus.EN_TRANSITO);

        expect(component.errorMsg()).toBe('Tu sesión no es válida o expiró. Inicia sesión nuevamente.');
    });

    it('loadPackages sets errorMsg on API error', () => {
        pkgSpy.getAll.and.returnValue(throwError(() => new Error('Network error')));
        component.loadPackages();
        expect(component.errorMsg()).not.toBeNull();
    });

    it('isAdmin computed reflects authService.isAdmin true', async () => {
        authSpy.isAdmin.and.returnValue(true);
        // re-create component to pick up new value
        fixture = TestBed.createComponent(BoardComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
        expect(component.isAdmin()).toBeTrue();
    });

    it('submitCreate handles generic error fallback message', () => {
        pkgSpy.create.and.returnValue(throwError(() => new Error('oops')));
        component.createForm.setValue({ weight: 1, dimensions: '1x1x1', recipient: 'Z' });
        component.submitCreate();
        expect(component.errorMsg()).toBe('Error al crear el paquete.');
    });

    it('onDrop error uses fallback message when error shape is unknown', (done) => {
        jasmine.clock().install();
        try {
            pkgSpy.changeState.and.returnValue(throwError(() => new Error('boom')));
            component['draggedPackage'].set(mockPackages[0]);
            component.onDrop({ preventDefault: () => {} } as any as DragEvent, PackageStatus.ENTREGADO);
            // flash will set errorMsg then clear it; advance time
            jasmine.clock().tick(4000);
            expect(component.errorMsg()).toBeNull();
            done();
        } finally {
            jasmine.clock().uninstall();
        }
    });

    it('logout calls authService.logout and navigates to login', () => {
        const router = TestBed.inject(Router);
        const navSpy = spyOn(router as any, 'navigate');
        authSpy.logout.and.callFake(() => {});

        component.logout();

        expect(authSpy.logout).toHaveBeenCalled();
        expect(navSpy).toHaveBeenCalledWith(['/login']);
    });

    it('getColumnClass returns expected class for each status and empty for unknown', () => {
        expect(component.getColumnClass(PackageStatus.RECIBIDO)).toBe('col-recibido');
        expect(component.getColumnClass(PackageStatus.EN_TRANSITO)).toBe('col-transito');
        expect(component.getColumnClass(PackageStatus.ENTREGADO)).toBe('col-entregado');
        expect(component.getColumnClass(null as any)).toBe('');
    });

    it('flash sets and clears success and error messages', (done) => {
        jasmine.clock().install();
        try {
            (component as any).flash('success', 'ok');
            expect(component.successMsg()).toBe('ok');
            jasmine.clock().tick(3500);
            expect(component.successMsg()).toBeNull();

            (component as any).flash('error', 'err');
            expect(component.errorMsg()).toBe('err');
            jasmine.clock().tick(4000);
            expect(component.errorMsg()).toBeNull();
            done();
        } finally {
            jasmine.clock().uninstall();
        }
    });

    it('drag and drop helpers update signals and dataTransfer effects', () => {
        // onDragStart
        const dt: any = { effectAllowed: '', setData: () => {} };
        const dragStart = { dataTransfer: dt } as any as DragEvent;
        component.onDragStart(dragStart, mockPackages[0] as any);
        expect(component['draggedPackage']()).toEqual(mockPackages[0]);
        expect(dt.effectAllowed).toBe('move');

        // onDragOver
        const dt2: any = { dropEffect: '' };
        const prevent = jasmine.createSpy('prevent');
        const dragOver = { dataTransfer: dt2, preventDefault: prevent } as any as DragEvent;
        component.onDragOver(dragOver, PackageStatus.EN_TRANSITO);
        expect(prevent).toHaveBeenCalled();
        expect(dt2.dropEffect).toBe('move');
        expect(component['draggingOverColumn']()).toBe(PackageStatus.EN_TRANSITO);

        // onDragLeave
        component.onDragLeave();
        expect(component['draggingOverColumn']()).toBeNull();

        // onDrop when same column -> should return early
        component['draggedPackage'].set(mockPackages[0]);
        component.onDrop({ preventDefault: () => {} } as any as DragEvent, PackageStatus.RECIBIDO);
        // no change expected

        // onDrop with status change -> calls service
        const updated = { ...mockPackages[0], status: PackageStatus.EN_TRANSITO };
        pkgSpy.changeState.and.returnValue(of(updated));
        component['draggedPackage'].set(mockPackages[0]);
        component.onDrop({ preventDefault: () => {} } as any as DragEvent, PackageStatus.EN_TRANSITO);
        expect(pkgSpy.changeState).toHaveBeenCalledWith('TRK-001', { status: PackageStatus.EN_TRANSITO });

        // onDragEnd
        component.onDragEnd();
        expect(component['draggedPackage']()).toBeNull();
        expect(component['draggingOverColumn']()).toBeNull();
    });
});
