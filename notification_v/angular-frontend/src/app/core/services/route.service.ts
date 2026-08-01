import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Route } from '../models/common.model';
import { ApiResponse } from '../models/api-response.model';
import { map } from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})
export class RouteService {
  constructor(private http: HttpClient) {}

  getAllRoutes(): Observable<Route[]> {
    return this.http.get<Route[]>(`${environment.routeService}`);
  }

  getRouteById(id: number): Observable<Route> {
    return this.http.get<Route>(`${environment.routeService}/${id}`);
  }

  getRouteByCode(routeCode: string): Observable<Route> {
    return this.http.get<Route>(`${environment.routeService}/code/${routeCode}`);
  }

  searchRoutes(origin: string, destination: string): Observable<Route[]> {
    const params = new HttpParams()
      .set('origin', origin)
      .set('destination', destination);

    return this.http.get<Route[]>(`${environment.routeService}/search`, { params });
  }

  createRoute(route: Partial<Route>): Observable<ApiResponse<Route>> {
    return this.http.post<any>(`${environment.routeService}`, route).pipe(
      map(raw => {
        // Expected backend shape: { success, message, route }
        if (raw && typeof raw === 'object') {
          if ('route' in raw) {
            return { success: !!raw.success, message: raw.message, data: raw.route as Route };
          }
          // Direct entity fallback (raw is the Route itself)
          if ('routeId' in raw) {
            return { success: true, data: raw as Route };
          }
        }
        return { success: false, message: raw?.message || 'Unexpected create route response shape' };
      })
    );
  }

  updateRoute(id: number, route: Partial<Route>): Observable<ApiResponse<Route>> {
    return this.http.put<any>(`${environment.routeService}/${id}`, route).pipe(
      map(raw => {
        if (raw && typeof raw === 'object') {
          if ('route' in raw) {
            return { success: !!raw.success, message: raw.message, data: raw.route as Route };
          }
          if ('routeId' in raw) {
            return { success: true, data: raw as Route };
          }
        }
        return { success: false, message: raw?.message || 'Unexpected update route response shape' };
      })
    );
  }

  deleteRoute(id: number): Observable<ApiResponse<any>> {
    return this.http.delete<ApiResponse<any>>(`${environment.routeService}/${id}`);
  }

  calculateDistance(origin: string, destination: string): number {
    // Basic distance calculation (in real app, use proper geolocation API)
    const distances: {[key: string]: number} = {
      'DELHI-MUMBAI': 1148,
      'MUMBAI-BANGALORE': 842,
      'DELHI-BANGALORE': 1742,
      'MUMBAI-CHENNAI': 1037,
      'DELHI-CHENNAI': 1759,
      'BANGALORE-CHENNAI': 347,
      'DELHI-GOA': 1447,
      'MUMBAI-GOA': 594,
      'DELHI-KOLKATA': 1305,
      'MUMBAI-KOLKATA': 1663
    };

    const key = `${origin}-${destination}`;
    const reverseKey = `${destination}-${origin}`;

    return distances[key] || distances[reverseKey] || 1000;
  }

  estimateDuration(distance: number): number {
    // Estimate flight duration based on distance (average speed ~500 km/h)
    return Math.round(distance / 500 * 60); // Return in minutes
  }
}
