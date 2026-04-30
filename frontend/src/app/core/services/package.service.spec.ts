import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { PackageService } from './package.service';
import { PackageStatus } from '../models/package.model';
import { environment } from '../../../environments/environment';

describe('PackageService', () => {
  let service: PackageService;
  let httpMock: HttpTestingController;
  const base = `${environment.apiUrl}/packages`;

  beforeEach(() => {
    TestBed.configureTestingModule({ imports: [HttpClientTestingModule] });
    service = TestBed.inject(PackageService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should be created', () => { expect(service).toBeTruthy(); });

  it('getAll() calls GET /packages', () => {
    service.getAll().subscribe(pkgs => expect(pkgs.length).toBe(1));
    const req = httpMock.expectOne(base);
    expect(req.request.method).toBe('GET');
    req.flush([{ trackingId: 'TRK-001', weight: 1, dimensions: '1x1x1', recipient: 'A', status: PackageStatus.RECIBIDO }]);
  });

  it('create() calls POST /packages', () => {
    service.create({ weight: 2, dimensions: '2x2x2', recipient: 'B' } as any).subscribe(pkg => {
      expect(pkg.trackingId).toBeTruthy();
    });
    const req = httpMock.expectOne(base);
    expect(req.request.method).toBe('POST');
    req.flush({ trackingId: 'TRK-002', weight: 2, dimensions: '2x2x2', recipient: 'B', status: PackageStatus.RECIBIDO });
  });

  it('changeState() calls PATCH /packages/:id/state', () => {
    service.changeState('TRK-001', { status: PackageStatus.EN_TRANSITO } as any).subscribe(pkg => {
      expect(pkg.status).toBe(PackageStatus.EN_TRANSITO);
    });
    const req = httpMock.expectOne(`${base}/TRK-001/state`);
    expect(req.request.method).toBe('PATCH');
    req.flush({ trackingId: 'TRK-001', weight: 1, dimensions: '1', recipient: 'A', status: PackageStatus.EN_TRANSITO });
  });
});
