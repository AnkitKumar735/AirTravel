import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { map, catchError } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { Crew, CrewStatus, CrewPosition } from '../models/common.model';
import { ApiResponse, PaginationResponse } from '../models/api-response.model';

export interface CreateCrewRequest {
  crewCode: string;
  name: string; // Changed from firstName/lastName to single name
  position: CrewPosition;
  status?: CrewStatus; // Made optional with default
}

export interface UpdateCrewRequest extends CreateCrewRequest {
  crewId: number;
}

@Injectable({
  providedIn: 'root'
})
export class CrewService {
  private baseUrl = environment.crewService; // unified config

  constructor(private http: HttpClient) {}

  // Get all crew members (backend returns List<Crew>)
  getAllCrew(page: number = 0, size: number = 10): Observable<ApiResponse<PaginationResponse<Crew>>> {
    return this.http.get<Crew[]>(this.baseUrl).pipe(
      map(list => {
        const total = list.length;
        const totalPages = size === 0 ? 1 : Math.ceil(total / size);
        const start = page * size;
        const end = Math.min(start + size, total);
        const content = list.slice(start, end);
        return {
          success: true,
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
        } as ApiResponse<PaginationResponse<Crew>>;
      }),
      catchError(error => {
        console.error('Failed to fetch crew data:', error);
        return of({
          success: false,
          message: error.status === 403 ? 'Access denied. Admin role required for crew management.' : 'Failed to fetch crew data',
          data: {
            content: [], totalElements: 0, totalPages: 0, currentPage: 0, size: 0, first: true, last: true, empty: true
          }
        } as ApiResponse<PaginationResponse<Crew>>);
      })
    );
  }

  // Get available crew members
  getAvailableCrew(): Observable<Crew[]> {
    return this.http.get<Crew[]>(`${this.baseUrl}/available`).pipe(
      catchError(error => {
        console.error('Failed to fetch available crew:', error);
        return of([]);
      })
    );
  }

  // Get available crew by position
  getAvailableCrewByPosition(position: CrewPosition): Observable<Crew[]> {
    return this.http.get<Crew[]>(`${this.baseUrl}/available/position/${position}`).pipe(
      catchError(error => {
        console.error('Failed to fetch available crew by position:', error);
        return of([]);
      })
    );
  }

  // Create new crew member
  createCrew(crewData: CreateCrewRequest): Observable<ApiResponse<Crew>> {
    console.log('Creating crew member with data:', crewData);
    console.log('Current user authenticated:', this.isUserAuthenticated());
    console.log('Current user role:', this.getCurrentUserRole());
    console.log('Auth token exists:', !!this.getAuthToken());

    const payload = {
      crewCode: crewData.crewCode,
      name: crewData.name,
      position: crewData.position,
      status: crewData.status || CrewStatus.AVAILABLE
    };

    // Let interceptor add Authorization. Only set content-type.
    return this.http.post<any>(this.baseUrl, payload).pipe(
      map(response => {
        if (response.success && response.crew) {
          return { success: true, message: response.message, data: response.crew } as ApiResponse<Crew>;
        }
        return response;
      }),
      catchError(error => {
        console.error('Failed to create crew member:', error);
        if (error.status === 403) {
          let errorMessage = 'Access denied. ';
          if (!this.isUserAuthenticated()) errorMessage += 'Please log in as an admin.';
          else if (this.getCurrentUserRole() !== 'ADMIN') errorMessage += 'Admin role required.';
          else errorMessage += 'Token may be expired.';
          return of({ success: false, message: errorMessage, data: undefined } as ApiResponse<Crew>);
        }
        return of({ success: false, message: error?.error?.message || 'Failed to create crew member', data: undefined } as ApiResponse<Crew>);
      })
    );
  }

  // Update crew member
  updateCrew(crewId: number, crewData: Partial<UpdateCrewRequest>): Observable<ApiResponse<Crew>> {
    return this.http.put<any>(`${this.baseUrl}/${crewId}`, crewData).pipe(
      map(response => {
        if (response.success && response.crew) {
          return { success: true, message: response.message, data: response.crew } as ApiResponse<Crew>;
        }
        return response;
      }),
      catchError(error => {
        console.error('Failed to update crew member:', error);
        if (error.status === 403) {
          return of({ success: false, message: 'Access denied. Admin role required.', data: undefined } as ApiResponse<Crew>);
        }
        return of({ success: false, message: error?.error?.message || 'Failed to update crew member', data: undefined } as ApiResponse<Crew>);
      })
    );
  }

  // Update crew status
  updateCrewStatus(crewId: number, status: CrewStatus): Observable<ApiResponse<Crew>> {
    return this.http.put<any>(`${this.baseUrl}/${crewId}/status`, { status }).pipe(
      map(response => {
        if (response.success && response.crew) {
          return {
            success: true,
            message: response.message,
            data: response.crew
          } as ApiResponse<Crew>;
        }
        return response;
      }),
      catchError(error => {
        console.error('Failed to update crew status:', error);
        return of({
          success: false,
          message: error.error?.message || 'Failed to update crew status',
          data: undefined
        } as ApiResponse<Crew>);
      })
    );
  }

  // Delete crew member
  deleteCrew(crewId: number): Observable<ApiResponse<void>> {
    return this.http.delete<any>(`${this.baseUrl}/${crewId}`).pipe(
      map(response => ({
        success: response.success,
        message: response.message
      })),
      catchError(error => {
        console.error('Failed to delete crew member:', error);
        return of({
          success: false,
          message: error.error?.message || 'Failed to delete crew member'
        } as ApiResponse<void>);
      })
    );
  }

  // Get crew statistics
  getCrewStatistics(): Observable<ApiResponse<any>> {
    return this.getAllCrew(0, 1000).pipe(
      map(response => {
        const crew = response.data?.content || [];
        const totalCrew = crew.length;
        const availableCrew = crew.filter(c => c.status === CrewStatus.AVAILABLE).length;
        const assignedCrew = crew.filter(c => c.status === CrewStatus.ASSIGNED).length;
        const unavailableCrew = crew.filter(c => c.status === CrewStatus.UNAVAILABLE).length;
        const onDutyCrew = assignedCrew; // expose alias expected by UI
        return {
          success: true,
          data: {
            totalCrew,
            availableCrew,
            assignedCrew,
            unavailableCrew,
            onDutyCrew
          }
        };
      }),
      catchError(error => {
        console.error('Failed to get crew statistics:', error);
        return of({
          success: false,
          message: 'Failed to get crew statistics',
          data: { totalCrew: 0, availableCrew: 0, assignedCrew: 0, unavailableCrew: 0 }
        });
      })
    );
  }

  // Check if crew is assigned to any flight - simplified approach
  isCrewAssigned(crewId: number): Observable<boolean> {
    // Get all flights and check if crew is assigned to any of them
    return this.http.get<any[]>(`${environment.flightService}`).pipe(
      map(flights => {
        if (!flights || !Array.isArray(flights)) {
          return false;
        }
        // Check if crew is assigned to any flight
        return flights.some(flight =>
          flight.assignedCrew &&
          Array.isArray(flight.assignedCrew) &&
          flight.assignedCrew.some((crew: any) => crew.crewId === crewId)
        );
      }),
      catchError(error => {
        console.error('Error checking crew assignment:', error);
        return of(false);
      })
    );
  }

  // Check if crew is assigned to active (non-cancelled) flights
  isCrewAssignedToActiveFlights(crewId: number): Observable<{ assigned: boolean; flightDetails?: any[] }> {
    return this.http.get<any[]>(`${environment.flightService}`).pipe(
      map(flights => {
        if (!flights || !Array.isArray(flights)) {
          return { assigned: false, flightDetails: [] };
        }

        // Filter flights where this crew member is assigned and flight is active (not cancelled)
        const activeFlightsWithCrew = flights.filter(flight => {
          // Check if crew is assigned to this flight
          const isCrewAssigned = flight.assignedCrew &&
            Array.isArray(flight.assignedCrew) &&
            flight.assignedCrew.some((crew: any) => crew.crewId === crewId);

          // Check if flight is active (not cancelled or completed)
          const isFlightActive = flight.status &&
            !['CANCELLED', 'ARRIVED', 'COMPLETED'].includes(flight.status.toString().toUpperCase());

          return isCrewAssigned && isFlightActive;
        });

        return {
          assigned: activeFlightsWithCrew.length > 0,
          flightDetails: activeFlightsWithCrew.map(flight => ({
            flightId: flight.flightId,
            flightNumber: flight.flightNumber,
            status: flight.status,
            departureTime: flight.departureTime,
            originCity: flight.originCity,
            destinationCity: flight.destinationCity
          }))
        };
      }),
      catchError(error => {
        console.error('Error checking crew assignment to active flights:', error);
        return of({ assigned: false, flightDetails: [] });
      })
    );
  }

  private getAuthToken(): string | null {
    return localStorage.getItem('air-travel-jwt-token') ||
           localStorage.getItem('access_token') ||
           localStorage.getItem('jwt_token');
  }

  private isUserAuthenticated(): boolean {
    const token = this.getAuthToken();
    if (!token) return false;
    try { const payload = JSON.parse(atob(token.split('.')[1])); return (payload.exp * 1000) > Date.now(); } catch { return false; }
  }

  private getCurrentUserRole(): string | null {
    const token = this.getAuthToken();
    if (!token) return null;
    try { const payload = JSON.parse(atob(token.split('.')[1])); return payload.role || payload.authorities?.[0] || null; } catch { return null; }
  }
}
