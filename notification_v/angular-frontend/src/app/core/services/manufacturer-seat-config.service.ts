import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { map, catchError } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';

export interface ManufacturerSeatConfig {
  manufacturerId: number;
  manufacturer: string;
  economySeats: number;
  businessSeats: number;
  firstClassSeats: number;
  totalCapacity: number;
  createdAt?: string;
  updatedAt?: string;
}

@Injectable({
  providedIn: 'root'
})
export class ManufacturerSeatConfigService {
  private baseUrl = `${environment.aircraftService}/manufacturer-configs`; // Backend API endpoint

  constructor(private http: HttpClient) { }

  /**
   * Fallback manufacturer configurations (used when backend is unavailable)
   */
  private fallbackConfigs: ManufacturerSeatConfig[] = [
    {
      manufacturerId: 1,
      manufacturer: 'Boeing',
      economySeats: 150,
      businessSeats: 20,
      firstClassSeats: 8,
      totalCapacity: 178
    },
    {
      manufacturerId: 2,
      manufacturer: 'Airbus',
      economySeats: 162,
      businessSeats: 28,
      firstClassSeats: 12,
      totalCapacity: 202
    },
    {
      manufacturerId: 3,
      manufacturer: 'Embraer',
      economySeats: 76,
      businessSeats: 12,
      firstClassSeats: 4,
      totalCapacity: 92
    },
    {
      manufacturerId: 4,
      manufacturer: 'Bombardier',
      economySeats: 70,
      businessSeats: 10,
      firstClassSeats: 4,
      totalCapacity: 84
    },
    {
      manufacturerId: 5,
      manufacturer: 'ATR',
      economySeats: 68,
      businessSeats: 4,
      firstClassSeats: 0,
      totalCapacity: 72
    },
    {
      manufacturerId: 6,
      manufacturer: 'Cessna',
      economySeats: 8,
      businessSeats: 4,
      firstClassSeats: 0,
      totalCapacity: 12
    },
    {
      manufacturerId: 7,
      manufacturer: 'Gulfstream',
      economySeats: 12,
      businessSeats: 8,
      firstClassSeats: 4,
      totalCapacity: 24
    },
    {
      manufacturerId: 8,
      manufacturer: 'Dassault',
      economySeats: 10,
      businessSeats: 6,
      firstClassSeats: 2,
      totalCapacity: 18
    }
  ];

  /**
   * Get all manufacturer seat configurations from backend
   */
  getAllManufacturerConfigs(): Observable<ApiResponse<ManufacturerSeatConfig[]>> {
    return this.http.get<ManufacturerSeatConfig[]>(this.baseUrl).pipe(
      map(configs => ({
        success: true,
        message: 'Manufacturer configurations loaded successfully from backend',
        data: configs
      })),
      catchError(error => {
        console.warn('Backend manufacturer configs endpoint not available, using fallback:', error);
        return of({
          success: true,
          message: 'Using fallback manufacturer configurations (backend unavailable)',
          data: this.fallbackConfigs
        });
      })
    );
  }

  /**
   * Get seat configuration for a specific manufacturer
   */
  getConfigurationByManufacturer(manufacturer: string): Observable<ApiResponse<ManufacturerSeatConfig | null>> {
    return this.http.get<ManufacturerSeatConfig>(`${this.baseUrl}/by-manufacturer/${encodeURIComponent(manufacturer)}`).pipe(
      map(config => ({
        success: true,
        message: 'Manufacturer configuration found',
        data: config
      })),
      catchError(error => {
        console.warn(`Configuration for ${manufacturer} not found:`, error);
        return of({
          success: false,
          message: `No configuration found for manufacturer: ${manufacturer}`,
          data: null
        });
      })
    );
  }

  /**
   * Get all available manufacturers
   */
  getAvailableManufacturers(): Observable<ApiResponse<string[]>> {
    return this.getAllManufacturerConfigs().pipe(
      map(response => ({
        success: response.success,
        message: 'Available manufacturers loaded',
        data: response.data?.map(config => config.manufacturer) || []
      }))
    );
  }

  /**
   * Create a new manufacturer seat configuration (Admin only)
   */
  createManufacturerConfig(config: Omit<ManufacturerSeatConfig, 'manufacturerId' | 'createdAt' | 'updatedAt'>): Observable<ApiResponse<ManufacturerSeatConfig>> {
    return this.http.post<ManufacturerSeatConfig>(this.baseUrl, config).pipe(
      map(newConfig => ({
        success: true,
        message: 'Manufacturer configuration created successfully',
        data: newConfig
      })),
      catchError(error => of({
        success: false,
        message: error.error?.message || 'Failed to create manufacturer configuration'
      }))
    );
  }

  /**
   * Update an existing manufacturer seat configuration (Admin only)
   */
  updateManufacturerConfig(manufacturerId: number, config: Partial<ManufacturerSeatConfig>): Observable<ApiResponse<ManufacturerSeatConfig>> {
    return this.http.put<ManufacturerSeatConfig>(`${this.baseUrl}/${manufacturerId}`, config).pipe(
      map(updatedConfig => ({
        success: true,
        message: 'Manufacturer configuration updated successfully',
        data: updatedConfig
      })),
      catchError(error => of({
        success: false,
        message: error.error?.message || 'Failed to update manufacturer configuration'
      }))
    );
  }

  /**
   * Delete a manufacturer seat configuration (Admin only)
   */
  deleteManufacturerConfig(manufacturerId: number): Observable<ApiResponse<void>> {
    return this.http.delete<void>(`${this.baseUrl}/${manufacturerId}`).pipe(
      map(() => ({
        success: true,
        message: 'Manufacturer configuration deleted successfully',
        data: undefined
      })),
      catchError(error => of({
        success: false,
        message: error.error?.message || 'Failed to delete manufacturer configuration'
      }))
    );
  }
}
