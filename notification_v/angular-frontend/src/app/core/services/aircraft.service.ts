import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { map, catchError } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { Aircraft, AircraftStatus } from '../models/common.model';
import { ApiResponse, PaginationResponse } from '../models/api-response.model';

export interface CreateAircraftRequest {
  aircraftCode: string;
  model: string;
  manufacturer: string;
  capacity: number;
  status: AircraftStatus;
  economySeats?: number;
  businessSeats?: number;
  firstClassSeats?: number;
}

export interface UpdateAircraftRequest extends CreateAircraftRequest {
  aircraftId: number;
}

@Injectable({
  providedIn: 'root'
})
export class AircraftService {
  private baseUrl = environment.aircraftService; // http://localhost:8080/api/aircraft
  constructor(private http: HttpClient) {}

  // Normalizes any backend response shape into an Aircraft[] list
  private normalizeAircraftResponse(raw: any): Aircraft[] {
    if (!raw) return [];
    if (Array.isArray(raw)) return raw as Aircraft[];
    // Common wrapped formats
    if (Array.isArray(raw.content)) return raw.content as Aircraft[];
    if (Array.isArray(raw.data)) return raw.data as Aircraft[];
    if (Array.isArray(raw.aircraft)) return raw.aircraft as Aircraft[];
    if (raw.data && Array.isArray(raw.data.content)) return raw.data.content as Aircraft[];
    if (Array.isArray(raw.list)) return raw.list as Aircraft[]; // additional fallback
    if (Array.isArray(raw.aircraftList)) return raw.aircraftList as Aircraft[]; // additional fallback
    // Single object case (backend returns a single aircraft when only one exists)
    if (raw.aircraftId) return [raw as Aircraft];
    return [];
  }

  // Get all aircraft - backend returns array OR wrapped object
  getAllAircraft(page: number = 0, size: number = 10): Observable<ApiResponse<PaginationResponse<Aircraft>>> {
    return this.http.get<any>(this.baseUrl).pipe(
      map(raw => {
        console.log('[AircraftService] Raw aircraft response:', raw);
        const aircraftList = this.normalizeAircraftResponse(raw);
        console.log('[AircraftService] Normalized aircraft list length:', aircraftList.length);
        return this.toPaginatedResponse(aircraftList, page, size, true);
      }),
      catchError(error => {
        console.warn('Aircraft endpoint not available or unexpected shape:', error);
        if (error.status === 403) {
          return of({
            success: false,
            message: 'Access denied. Admin role required for aircraft management.',
            data: this.emptyPage(page)
          } as ApiResponse<PaginationResponse<Aircraft>>);
        }
        return of({
          success: false,
          message: 'Failed to load aircraft',
          data: this.emptyPage(page)
        } as ApiResponse<PaginationResponse<Aircraft>>);
      })
    );
  }

  // Emergency data recovery - try multiple endpoints
  recoverAircraftData(): Observable<Aircraft[]> {
    const endpoints = [
      this.baseUrl,
      this.baseUrl + '/all',
      this.baseUrl.replace('/aircraft', '/aircrafts'),
      this.baseUrl + '?status=ACTIVE',
      this.baseUrl + '?status=MAINTENANCE',
      this.baseUrl + '?status=INACTIVE'
    ];

    console.log('[AircraftService] Starting emergency data recovery...');

    const tryEndpoint = (index: number): Observable<Aircraft[]> => {
      if (index >= endpoints.length) {
        console.warn('[AircraftService] All endpoints failed, returning cached data');
        return of(this.getStoredAircraft());
      }

      console.log(`[AircraftService] Trying endpoint ${index + 1}/${endpoints.length}: ${endpoints[index]}`);
      return this.http.get<any>(endpoints[index]).pipe(
        map(response => {
          const normalized = this.normalizeAircraftResponse(response);
          if (normalized.length > 0) {
            console.log(`[AircraftService] SUCCESS! Found ${normalized.length} aircraft at endpoint: ${endpoints[index]}`);
            this.storeAircraft(normalized);
            return normalized;
          }
          throw new Error('Empty response');
        }),
        catchError(() => tryEndpoint(index + 1))
      );
    };

    return tryEndpoint(0);
  }

  // Create new aircraft
  createAircraft(aircraftData: CreateAircraftRequest): Observable<ApiResponse<Aircraft>> {
    return this.http.post<any>(this.baseUrl, aircraftData).pipe(
      map(response => {
        // Handle direct aircraft object response from backend
        if (response && response.aircraftId) {
          const aircraft = response as Aircraft;
          this.addStoredAircraft(aircraft);
          return {
            success: true,
            message: 'Aircraft created successfully',
            data: aircraft
          };
        }
        // Handle wrapped response format
        if (response.success && response.aircraft) {
          const aircraft = response.aircraft as Aircraft;
          this.addStoredAircraft(aircraft);
          return {
            success: true,
            message: response.message || 'Aircraft created successfully',
            data: aircraft
          };
        }
        return { success: false, message: response.message || 'Failed to create aircraft' };
      }),
      catchError(error => {
        console.warn('Create aircraft endpoint error:', error);
        if (error.status === 403) {
          return of({ success: false, message: 'Access denied. Admin privileges required.' });
        }
        // Offline fallback creation (only if NOT auth error)
        const newAircraft: Aircraft = {
          aircraftId: Math.floor(Math.random() * 100000) + 100,
          aircraftCode: aircraftData.aircraftCode,
          model: aircraftData.model,
          manufacturer: aircraftData.manufacturer,
          capacity: aircraftData.capacity,
          status: aircraftData.status,
          createdAt: new Date().toISOString(),
          updatedAt: new Date().toISOString()
        };
        this.addStoredAircraft(newAircraft);
        return of({ success: true, message: 'Aircraft created locally (offline mode)', data: newAircraft });
      })
    );
  }

  // Configure seat layout for aircraft
  configureSeatLayout(aircraftId: number, seatConfiguration: {economySeats: number, businessSeats: number, firstClassSeats: number}): Observable<ApiResponse<Aircraft>> {
    return this.http.post<any>(`${this.baseUrl}/${aircraftId}/configure-seats`, seatConfiguration).pipe(
      map(response => {
        // Handle direct aircraft object response from backend
        if (response && response.aircraftId) {
          const aircraft = response as Aircraft;
          this.updateStoredAircraft(aircraft);
          return {
            success: true,
            message: 'Seat configuration saved successfully',
            data: aircraft
          };
        }
        // Handle wrapped response format
        if (response.success && response.aircraft) {
          const aircraft = response.aircraft as Aircraft;
          this.updateStoredAircraft(aircraft);
          return {
            success: true,
            message: response.message || 'Seat configuration saved successfully',
            data: aircraft
          };
        }
        return { success: false, message: response.message || 'Failed to configure seats' };
      }),
      catchError(error => {
        console.warn('Configure seats endpoint error:', error);
        if (error.status === 403) {
          return of({ success: false, message: 'Access denied. Admin privileges required.' });
        }
        // Offline fallback - simulate seat configuration
        const storedAircraft = this.getStoredAircraft();
        const aircraft = storedAircraft.find(a => a.aircraftId === aircraftId);
        if (aircraft) {
          // Add seat configuration properties to the aircraft object
          const configuredAircraft = {
            ...aircraft,
            economySeats: seatConfiguration.economySeats,
            businessSeats: seatConfiguration.businessSeats,
            firstClassSeats: seatConfiguration.firstClassSeats,
            capacity: seatConfiguration.economySeats + seatConfiguration.businessSeats + seatConfiguration.firstClassSeats,
            seatConfigurationLocked: true,
            updatedAt: new Date().toISOString()
          };
          this.updateStoredAircraft(configuredAircraft);
          return of({
            success: true,
            message: 'Seat configuration saved locally (offline mode)',
            data: configuredAircraft
          });
        }
        return of({ success: false, message: 'Aircraft not found for seat configuration' });
      })
    );
  }

  updateAircraft(aircraftId: number, aircraftData: Partial<UpdateAircraftRequest>): Observable<ApiResponse<Aircraft>> {
    console.log('[AircraftService] Updating aircraft', aircraftId, 'payload:', aircraftData);
    return this.http.put<any>(`${this.baseUrl}/${aircraftId}`, aircraftData).pipe(
      map(response => {
        // Accept direct object (backend returns raw Aircraft)
        if (response && response.aircraftId) {
          const aircraft = response as Aircraft;
            this.updateStoredAircraft(aircraft);
          return { success: true, message: 'Aircraft updated', data: aircraft };
        }
        if (response.success && response.aircraft) {
          const aircraft = response.aircraft as Aircraft;
          this.updateStoredAircraft(aircraft);
          return { success: true, message: response.message || 'Aircraft updated', data: aircraft };
        }
        return { success: false, message: response.message || 'Failed to update aircraft' };
      }),
      catchError(error => {
        console.error('[AircraftService] Update failed:', error);
        return of({ success: false, message: error.error?.message || 'Failed to update aircraft' });
      })
    );
  }

  deleteAircraft(aircraftId: number): Observable<ApiResponse<void>> {
    return this.http.delete<any>(`${this.baseUrl}/${aircraftId}`).pipe(
      map(response => {
        if (response.success) {
          this.removeStoredAircraft(aircraftId);
          return { success: true, message: response.message || 'Aircraft deleted', data: undefined };
        }
        return { success: false, message: response.message || 'Failed to delete aircraft' };
      }),
      catchError(error => {
        if (error.status === 403) {
          return of({ success: false, message: 'Access denied. Admin privileges required.' });
        }
        // Attempt local removal
        this.removeStoredAircraft(aircraftId);
        return of({ success: true, message: 'Aircraft deleted locally (offline mode)', data: undefined });
      })
    );
  }

  getAircraftStatistics(): Observable<ApiResponse<any>> {
    return this.getAllAircraft(0, 1000).pipe(
      map(response => {
        const list = response.data?.content || [];
        const active = list.filter(a => a.status === AircraftStatus.ACTIVE).length;
        const maint = list.filter(a => a.status === AircraftStatus.MAINTENANCE).length;
        const inactive = list.filter(a => a.status === AircraftStatus.INACTIVE).length;
        return {
          success: true,
          data: {
            totalAircraft: list.length,
            activeAircraft: active,
            maintenanceAircraft: maint,
            inactiveAircraft: inactive
          }
        } as ApiResponse<any>;
      }),
      catchError(err => {
        console.warn('Stat calculation failed:', err);
        return of({ success: false, message: 'Failed to load aircraft statistics' });
      })
    );
  }

  // Public helpers used by other components
  getAircraftCount(): number {
    // Remove cache dependency - this should not be used for metrics
    return 0;
  }

  getAvailableAircraftForFlights(): Aircraft[] {
    // This method should fetch from backend when needed, not cache
    return [];
  }
  getLocalCachedAircraft(): Aircraft[] { return this.getStoredAircraft(); }

  // Pagination helper
  private toPaginatedResponse(list: Aircraft[], page: number, size: number, success: boolean): ApiResponse<PaginationResponse<Aircraft>> {
    const total = list.length;
    const totalPages = size === 0 ? 1 : Math.ceil(total / size);
    const start = page * size;
    const end = Math.min(start + size, total);
    const content = list.slice(start, end);
    return {
      success,
      data: {
        content,
        totalElements: total,
        totalPages,
        currentPage: page,
        size: content.length,
        first: page === 0,
        last: page >= totalPages - 1,
        empty: content.length === 0
      }
    } as ApiResponse<PaginationResponse<Aircraft>>;
  }

  private emptyPage(page: number): PaginationResponse<Aircraft> {
    return { content: [], totalElements: 0, totalPages: 0, currentPage: page, size: 0, first: true, last: true, empty: true } as any;
  }

  // Local storage methods
  private getStoredAircraft(): Aircraft[] { try { return JSON.parse(localStorage.getItem('admin_aircraft') || '[]'); } catch { return []; } }
  private storeAircraft(aircraft: Aircraft[]): void { try { localStorage.setItem('admin_aircraft', JSON.stringify(aircraft)); } catch {} }
  private addStoredAircraft(aircraft: Aircraft): void { const list = this.getStoredAircraft(); list.unshift(aircraft); this.storeAircraft(list); }
  private removeStoredAircraft(aircraftId: number): void { const list = this.getStoredAircraft().filter(a => a.aircraftId !== aircraftId); this.storeAircraft(list); }
  private updateStoredAircraft(aircraft: Aircraft): void {
    const list = this.getStoredAircraft().filter(a => a.aircraftId !== aircraft.aircraftId);
    list.unshift(aircraft);
    this.storeAircraft(list);
  }

  // Update only aircraft status
  updateAircraftStatus(aircraftId: number, status: AircraftStatus): Observable<ApiResponse<Aircraft>> {
    console.log('[AircraftService] Updating aircraft status', aircraftId, status);
    return this.http.put<any>(`${this.baseUrl}/${aircraftId}/status`, { status }).pipe(
      map(response => {
        // Handle raw Aircraft object response
        if (response && response.aircraftId) {
          const aircraft = response as Aircraft;
          this.updateStoredAircraft(aircraft);
          return { success: true, message: 'Status updated', data: aircraft };
        }
        if (response.success && response.aircraft) {
          const aircraft = response.aircraft as Aircraft;
          this.updateStoredAircraft(aircraft);
          return { success: true, message: response.message || 'Status updated', data: aircraft };
        }
        return { success: false, message: response.message || 'Failed to update aircraft status' };
      }),
      catchError(error => {
        console.error('[AircraftService] Status update failed:', error);
        return of({ success: false, message: error.error?.message || 'Failed to update aircraft status' });
      })
    );
  }

  isAircraftAssigned(aircraftId: number): Observable<boolean> {
    // Replace with actual backend API if available
    return this.http.get<{ assigned: boolean }>(`${this.baseUrl}/${aircraftId}/assigned`).pipe(
      map(res => !!res.assigned),
      catchError(() => of(false))
    );
  }

  getAircraftById(aircraftId: number): Observable<ApiResponse<Aircraft>> {
    return this.http.get<any>(`${this.baseUrl}/${aircraftId}`).pipe(
      map(response => {
        // Backend may return direct object or wrapped
        const aircraft = response?.aircraftId ? response : (response?.aircraft || response?.data);
        if (aircraft && aircraft.aircraftId) {
          return { success: true, data: aircraft } as ApiResponse<Aircraft>;
        }
        return { success: false, message: 'Aircraft not found' } as ApiResponse<Aircraft>;
      }),
      catchError(err => of({ success: false, message: err.error?.message || 'Failed to fetch aircraft' } as ApiResponse<Aircraft>))
    );
  }
}
