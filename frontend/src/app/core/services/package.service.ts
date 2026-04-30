import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Package, CreatePackageRequest, ChangeStateRequest } from '../models/package.model';
import { Observable } from 'rxjs';

/**
 * Service for managing packages through the backend API.
 */
@Injectable({ providedIn: 'root' })
export class PackageService {
    private readonly baseUrl = `${environment.apiUrl}/packages`;

    constructor(private http: HttpClient) { }

    getAll(): Observable<Package[]> {
        return this.http.get<Package[]>(this.baseUrl);
    }

    create(request: CreatePackageRequest): Observable<Package> {
        return this.http.post<Package>(this.baseUrl, request);
    }

    changeState(trackingId: string, request: ChangeStateRequest): Observable<Package> {
        return this.http.patch<Package>(`${this.baseUrl}/${trackingId}/state`, request);
    }
}
