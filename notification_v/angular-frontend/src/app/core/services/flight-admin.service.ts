import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, of, forkJoin } from 'rxjs';
import { map, catchError, switchMap } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { Flight, FlightStatus } from '../models/flight.model';
import { ApiResponse, PaginationResponse } from '../models/api-response.model';
import { FlightPricingService } from './flight-pricing.service';
import { CrewService } from './crew.service';
import { CrewStatus } from '../models/common.model';

export interface CreateFlightRequest {
  flightNumber: string;
  origin: string;
  destination: string;
  departureTime: string; // ISO string
  arrivalTime: string;   // ISO string
  aircraftId: number;
  basePrice: number;     // Frontend concept; mapped to backend price
  availableSeats: number; // Frontend concept; mapped to backend totalSeats
  economySeats: number;
  economyPrice: number;  // Make required - backend validation needs this
  businessSeats: number; // Make required for consistency
  businessPrice: number; // Make required - backend validation needs this
  firstClassSeats: number; // Make required for consistency
  firstClassPrice: number; // Make required - backend validation needs this
  assignedCrewIds?: number[]; // Mapped to crewIds
  routeId?: number; // NEW optional route reference
}

export interface UpdateFlightRequest extends CreateFlightRequest {
  flightId: number;
  status?: FlightStatus; // Add optional status field for automatic updates
}

interface BackendFlightResponse { // Shape from FlightResponse DTO (adjust properties as needed)
  flightId: number;
  flightNumber: string;
  originCity: string;
  destinationCity: string;
  departureTime: string;
  arrivalTime: string;
  price: number;
  totalSeats: number;
  availableSeats?: number;
  status: string;
  aircraftId?: number; // Added missing field
  routeId?: number; // Added missing field
  createdAt?: string;
  updatedAt?: string;
  // Backend likely returns snake_case field names matching database columns
  economy_price?: number; business_price?: number; first_class_price?: number;
  economy_seats?: number; business_seats?: number; first_class_seats?: number;
  available_economy_seats?: number; available_business_seats?: number; available_first_class_seats?: number;
  // Also support camelCase in case backend does conversion
  economyPrice?: number; businessPrice?: number; firstClassPrice?: number;
  economySeats?: number; businessSeats?: number; firstClassSeats?: number;
  availableEconomySeats?: number; availableBusinessSeats?: number; availableFirstClassSeats?: number;
  assignedCrew?: any[]; // Added missing field
}

@Injectable({ providedIn: 'root' })
export class FlightAdminService {
  private baseUrl = environment.flightService; // http://localhost:8080/api/flights

  constructor(private http: HttpClient, private pricingService: FlightPricingService, private crewService: CrewService) {}

  private normalizeDateTime(value: string): string {
    if (!value) return value;

    // Handle datetime-local input format: YYYY-MM-DDTHH:mm
    if (/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}$/.test(value)) {
      return value + ':00'; // Add seconds for backend compatibility
    }

    // If already in full format, return as is
    if (/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}$/.test(value)) {
      return value;
    }

    // For any other format, try to parse and format properly
    try {
      const date = new Date(value);
      if (isNaN(date.getTime())) {
        console.error('Invalid datetime value:', value);
        return value;
      }
      // Return in YYYY-MM-DDTHH:mm:ss format
      return date.toISOString().slice(0, 19);
    } catch (error) {
      console.error('Error parsing datetime:', value, error);
      return value;
    }
  }

  // Convert backend FlightResponse to frontend Flight model
  private toFlightModel(b: BackendFlightResponse): Flight {
    console.log('=== MAPPING BACKEND TO FRONTEND MODEL ===');
    console.log('Backend response data:', JSON.stringify(b, null, 2));

    // CRITICAL DEBUG: Check what pricing fields actually exist
    console.log('=== PRICING FIELDS ANALYSIS ===');
    console.log('Available fields:', Object.keys(b));
    console.log('businessPrice:', (b as any).businessPrice);
    console.log('business_price:', (b as any).business_price);
    console.log('firstClassPrice:', (b as any).firstClassPrice);
    console.log('first_class_price:', (b as any).first_class_price);

    // Extract pricing data with comprehensive fallback checking
    let economyPrice = this.getNumberValue(b.economyPrice) ||
                      this.getNumberValue((b as any).economy_price) ||
                      this.getNumberValue(b.price) || 0;

    let businessPrice = this.getNumberValue(b.businessPrice) ||
                       this.getNumberValue((b as any).business_price) || 0;

    let firstClassPrice = this.getNumberValue(b.firstClassPrice) ||
                         this.getNumberValue((b as any).first_class_price) || 0;

    // TEMPORARY WORKAROUND: If backend doesn't return pricing data, try localStorage
    if ((businessPrice === 0 || firstClassPrice === 0) && b.flightId) {
      console.log('=== APPLYING PRICING WORKAROUND ===');
      const storedPricing = this.pricingService.getStoredPricingData(b.flightId);
      console.log('Stored pricing data found:', storedPricing);

      if (businessPrice === 0 && storedPricing.businessPrice) {
        businessPrice = storedPricing.businessPrice;
        console.log('Using stored business price:', businessPrice);
      }
      if (firstClassPrice === 0 && storedPricing.firstClassPrice) {
        firstClassPrice = storedPricing.firstClassPrice;
        console.log('Using stored first class price:', firstClassPrice);
      }
      if (economyPrice === 0 && storedPricing.economyPrice) {
        economyPrice = storedPricing.economyPrice;
        console.log('Using stored economy price:', economyPrice);
      }
    }

    console.log('=== EXTRACTED PRICING VALUES ===');
    console.log('Economy:', economyPrice, 'Business:', businessPrice, 'First:', firstClassPrice);

    // If backend isn't returning pricing data, log warning
    if ((businessPrice === 0 && firstClassPrice === 0 && economyPrice > 0) && !this.pricingService.getStoredPricingData(b.flightId).businessPrice) {
      console.warn('⚠️ BACKEND ISSUE: Economy price found but business/first class prices are 0');
      console.warn('⚠️ Check your backend API - it may not be returning business_price and first_class_price fields');
      console.warn('⚠️ Expected fields: business_price, first_class_price, business_seats, first_class_seats');
    }

    // Enhanced seat data extraction
    let economySeats = this.getNumberValue(b.economySeats) ||
                      this.getNumberValue((b as any).economy_seats) || 0;

    let businessSeats = this.getNumberValue(b.businessSeats) ||
                       this.getNumberValue((b as any).business_seats) || 0;

    let firstClassSeats = this.getNumberValue(b.firstClassSeats) ||
                         this.getNumberValue((b as any).first_class_seats) || 0;

    // Enhanced available seat data extraction
    let availableEconomySeats = this.getNumberValue(b.availableEconomySeats) ||
                               this.getNumberValue((b as any).available_economy_seats) || 0;

    let availableBusinessSeats = this.getNumberValue(b.availableBusinessSeats) ||
                                this.getNumberValue((b as any).available_business_seats) || 0;

    let availableFirstClassSeats = this.getNumberValue(b.availableFirstClassSeats) ||
                                  this.getNumberValue((b as any).available_first_class_seats) || 0;

    const totalSeats = this.getNumberValue(b.totalSeats) || 0;
    const availableSeats = this.getNumberValue(b.availableSeats) || totalSeats;

    // If available seats are 0 but regular seats have values, use regular seats as fallback
    if (availableEconomySeats === 0 && economySeats > 0) availableEconomySeats = economySeats;
    if (availableBusinessSeats === 0 && businessSeats > 0) availableBusinessSeats = businessSeats;
    if (availableFirstClassSeats === 0 && firstClassSeats > 0) availableFirstClassSeats = firstClassSeats;

    // TEMPORARY WORKAROUND: If all class seats are 0 but totalSeats exists, calculate distribution
    if (totalSeats > 0 && economySeats === 0 && businessSeats === 0 && firstClassSeats === 0) {
      console.log('=== APPLYING SEAT DISTRIBUTION WORKAROUND ===');
      console.log('Backend returned totalSeats:', totalSeats, 'but individual class seats are all 0');

      // Use standard airline seat distribution ratios as fallback
      economySeats = Math.floor(totalSeats * 0.70); // 70% economy
      businessSeats = Math.floor(totalSeats * 0.20); // 20% business
      firstClassSeats = Math.floor(totalSeats * 0.10); // 10% first class

      // Adjust for rounding differences
      const calculatedTotal = economySeats + businessSeats + firstClassSeats;
      if (calculatedTotal < totalSeats) {
        economySeats += (totalSeats - calculatedTotal);
      }

      // Update available seats to match calculated seats
      availableEconomySeats = economySeats;
      availableBusinessSeats = businessSeats;
      availableFirstClassSeats = firstClassSeats;

      console.log('Calculated seat distribution - Economy:', economySeats, 'Business:', businessSeats, 'First:', firstClassSeats);
    }

    console.log('=== EXTRACTED VALUES ===');
    console.log('Prices - Economy:', economyPrice, 'Business:', businessPrice, 'First:', firstClassPrice);
    console.log('Seats - Economy:', economySeats, 'Business:', businessSeats, 'First:', firstClassSeats);
    console.log('Available Seats - Economy:', availableEconomySeats, 'Business:', availableBusinessSeats, 'First:', availableFirstClassSeats);
    console.log('Total/Available:', totalSeats, '/', availableSeats);

    const flightModel: Flight = {
      flightId: b.flightId,
      flightNumber: b.flightNumber,
      originCity: b.originCity,
      destinationCity: b.destinationCity,
      departureTime: b.departureTime,
      arrivalTime: b.arrivalTime,
      // Use extracted pricing values
      economyPrice: economyPrice,
      businessPrice: businessPrice,
      firstClassPrice: firstClassPrice,
      // Added basePrice mapped from backend price (or fallback to economyPrice)
      basePrice: this.getNumberValue((b as any).price) || economyPrice,
      // Use calculated/extracted seat counts
      economySeats: economySeats,
      businessSeats: businessSeats,
      firstClassSeats: firstClassSeats,
      availableEconomySeats: availableEconomySeats,
      availableBusinessSeats: availableBusinessSeats,
      availableFirstClassSeats: availableFirstClassSeats,
      totalSeats: totalSeats,
      availableSeats: availableSeats,
      status: b.status as FlightStatus,
      aircraftId: b.aircraftId,
      routeId: b.routeId,
      assignedCrew: b.assignedCrew || [],
      createdAt: b.createdAt ?? new Date().toISOString(),
      updatedAt: b.updatedAt ?? new Date().toISOString()
    };

    console.log('=== FINAL FLIGHT MODEL ===');
    console.log('Flight model created:', JSON.stringify(flightModel, null, 2));
    console.log('=== END MAPPING ===');

    return flightModel;
  }

  // Helper method to safely extract number values
  private getNumberValue(value: any): number | null {
    if (value === null || value === undefined || value === '') {
      return null;
    }
    const num = Number(value);
    return isNaN(num) ? null : num;
  }

  // Backend returns simple list, so we paginate client-side
  getAllFlights(page: number = 0, size: number = 10): Observable<ApiResponse<PaginationResponse<Flight>>> {
    return this.http.get<BackendFlightResponse[]>(this.baseUrl).pipe(
      map(list => {
        const flights = (list || []).map(f => this.toFlightModel(f));
        const totalElements = flights.length;
        const totalPages = size === 0 ? 1 : Math.ceil(totalElements / size);
        const start = page * size;
        const end = Math.min(start + size, totalElements);
        const content = flights.slice(start, end);
        return {
          success: true,
          data: {
            content,
            totalElements,
            totalPages,
            currentPage: page,
            size: content.length,
            first: page === 0,
            last: page >= totalPages - 1,
            empty: content.length === 0
          }
        } as ApiResponse<PaginationResponse<Flight>>;
      }),
      catchError(err => {
        console.warn('Flight list fetch failed:', err);
        return of({
          success: true,
          data: {
            content: [], totalElements: 0, totalPages: 0, currentPage: 0, size: 0, first: true, last: true, empty: true
          }
        } as ApiResponse<PaginationResponse<Flight>>);
      })
    );
  }

  // Create new flight (maps to FlightRequest backend DTO)
  createFlight(flightData: CreateFlightRequest): Observable<ApiResponse<Flight>> {
    const requestBody: {
      flightNumber: string;
      originCity: string;
      destinationCity: string;
      departureTime: string;
      arrivalTime: string;
      aircraftId: number;
      price: number;
      totalSeats: number;
      crewIds: number[];
      economyPrice: number;
      businessPrice: number;
      firstClassPrice: number;
      economySeats: number;
      businessSeats: number;
      firstClassSeats: number;
      routeId?: number;
    } = {
      flightNumber: flightData.flightNumber,
      originCity: flightData.origin,
      destinationCity: flightData.destination,
      departureTime: this.normalizeDateTime(flightData.departureTime),
      arrivalTime: this.normalizeDateTime(flightData.arrivalTime),
      aircraftId: flightData.aircraftId,
      price: flightData.basePrice,
      totalSeats: flightData.availableSeats,
      crewIds: flightData.assignedCrewIds || [],
      economyPrice: flightData.economyPrice,
      businessPrice: flightData.businessPrice,
      firstClassPrice: flightData.firstClassPrice,
      economySeats: flightData.economySeats,
      businessSeats: flightData.businessSeats,
      firstClassSeats: flightData.firstClassSeats,
      routeId: flightData.routeId
    };

    console.log('=== FLIGHT ADMIN SERVICE SENDING TO BACKEND ===');
    console.log('Request Body:', JSON.stringify(requestBody, null, 2));
    console.log('Pricing Data Being Sent:');
    console.log('- Economy Price:', requestBody.economyPrice);
    console.log('- Business Price:', requestBody.businessPrice);
    console.log('- First Class Price:', requestBody.firstClassPrice);
    console.log('- Economy Seats:', requestBody.economySeats);
    console.log('- Business Seats:', requestBody.businessSeats);
    console.log('- First Class Seats:', requestBody.firstClassSeats);

    return this.http.post<any>(this.baseUrl, requestBody).pipe(
      map(res => {
        console.log('=== BACKEND RESPONSE RECEIVED ===');
        console.log('Raw response:', JSON.stringify(res, null, 2));

        if (res?.success && res.flight) {
          console.log('Backend flight data:', JSON.stringify(res.flight, null, 2));
          console.log('Backend pricing data:');
          console.log('- Economy Price:', res.flight.economyPrice);
          console.log('- Business Price:', res.flight.businessPrice);
          console.log('- First Class Price:', res.flight.firstClassPrice);
          console.log('- Economy Seats:', res.flight.economySeats);
          console.log('- Business Seats:', res.flight.businessSeats);
          console.log('- First Class Seats:', res.flight.firstClassSeats);

          const flight = this.toFlightModel(res.flight as BackendFlightResponse);
          console.log('=== AFTER MAPPING TO FRONTEND MODEL ===');
          console.log('Mapped flight pricing:');
          console.log('- Economy Price:', flight.economyPrice);
          console.log('- Business Price:', flight.businessPrice);
          console.log('- First Class Price:', flight.firstClassPrice);
          console.log('- Economy Seats:', flight.economySeats);
          console.log('- Business Seats:', flight.businessSeats);
          console.log('- First Class Seats:', flight.firstClassSeats);

          this.pricingService.storePricingData(flight.flightId, {
            businessPrice: flight.businessPrice,
            firstClassPrice: flight.firstClassPrice,
            businessSeats: flight.businessSeats,
            firstClassSeats: flight.firstClassSeats,
            economyPrice: flight.economyPrice,
            economySeats: flight.economySeats
          });

          return { success: true, message: res.message || 'Flight created', data: flight };
        }
        console.log('Backend response missing flight data or success flag');
        return { success: false, message: res?.message || 'Failed to create flight' };
      }),
      catchError(err => {
        console.error('Failed to create flight:', err);
        return of({ success: false, message: err.error?.message || 'Failed to create flight' });
      })
    );
  }

  updateFlight(flightData: UpdateFlightRequest): Observable<ApiResponse<Flight>> {
    const requestBody: {
      flightNumber: string;
      originCity: string;
      destinationCity: string;
      departureTime: string;
      arrivalTime: string;
      aircraftId: number;
      price: number;
      totalSeats: number;
      crewIds: number[];
      economyPrice: number;
      businessPrice: number;
      firstClassPrice: number;
      economySeats: number;
      businessSeats: number;
      firstClassSeats: number;
      routeId?: number;
    } = {
      flightNumber: flightData.flightNumber,
      originCity: flightData.origin,
      destinationCity: flightData.destination,
      departureTime: this.normalizeDateTime(flightData.departureTime),
      arrivalTime: this.normalizeDateTime(flightData.arrivalTime),
      aircraftId: flightData.aircraftId,
      price: flightData.basePrice,
      totalSeats: flightData.availableSeats,
      crewIds: flightData.assignedCrewIds || [],
      economyPrice: flightData.economyPrice,
      businessPrice: flightData.businessPrice,
      firstClassPrice: flightData.firstClassPrice,
      economySeats: flightData.economySeats,
      businessSeats: flightData.businessSeats,
      firstClassSeats: flightData.firstClassSeats,
      routeId: flightData.routeId
    };

    console.log('=== UPDATING FLIGHT PRICES ===');
    console.log('Flight ID:', flightData.flightId);
    console.log('Pricing data being sent to backend:');
    console.log('- Economy Price:', requestBody.economyPrice);
    console.log('- Business Price:', requestBody.businessPrice);
    console.log('- First Class Price:', requestBody.firstClassPrice);

    // Store pricing data immediately to ensure consistency
    this.pricingService.storePricingData(flightData.flightId, {
      economyPrice: flightData.economyPrice,
      businessPrice: flightData.businessPrice,
      firstClassPrice: flightData.firstClassPrice,
      economySeats: flightData.economySeats,
      businessSeats: flightData.businessSeats,
      firstClassSeats: flightData.firstClassSeats
    });

    // First update the flight details
    return this.http.put<any>(`${this.baseUrl}/${flightData.flightId}`, requestBody).pipe(
      switchMap(res => {
        console.log('=== FLIGHT UPDATE RESPONSE ===');
        console.log('Raw backend response:', JSON.stringify(res, null, 2));

        if (res?.success || res?.flight || res) {
          // Handle different response formats from backend
          let flightResponseData = res.flight || res.data || res;

          // If backend doesn't return flight data, construct it from our request
          if (!flightResponseData || !flightResponseData.flightId) {
            console.log('⚠️ Backend did not return flight data, constructing from request...');
            flightResponseData = {
              flightId: flightData.flightId,
              flightNumber: requestBody.flightNumber,
              originCity: requestBody.originCity,
              destinationCity: requestBody.destinationCity,
              departureTime: requestBody.departureTime,
              arrivalTime: requestBody.arrivalTime,
              aircraftId: requestBody.aircraftId,
              price: requestBody.price,
              totalSeats: requestBody.totalSeats,
              economyPrice: requestBody.economyPrice,
              businessPrice: requestBody.businessPrice,
              firstClassPrice: requestBody.firstClassPrice,
              economySeats: requestBody.economySeats,
              businessSeats: requestBody.businessSeats,
              firstClassSeats: requestBody.firstClassSeats,
              status: flightData.status || 'SCHEDULED'
            };
          }

          const flight = this.toFlightModel(flightResponseData as BackendFlightResponse);

          console.log('=== VERIFYING UPDATED PRICING ===');
          console.log('Flight after backend update:');
          console.log('- Economy Price:', flight.economyPrice);
          console.log('- Business Price:', flight.businessPrice);
          console.log('- First Class Price:', flight.firstClassPrice);

          // Ensure the flight has the correct pricing data
          const enhancedFlight: Flight = {
            ...flight,
            economyPrice: flightData.economyPrice,
            businessPrice: flightData.businessPrice,
            firstClassPrice: flightData.firstClassPrice,
            basePrice: flightData.basePrice,
            economySeats: flightData.economySeats,
            businessSeats: flightData.businessSeats,
            firstClassSeats: flightData.firstClassSeats
          };

          console.log('=== FINAL PRICING VERIFICATION ===');
          console.log('Enhanced flight pricing:');
          console.log('- Economy Price:', enhancedFlight.economyPrice);
          console.log('- Business Price:', enhancedFlight.businessPrice);
          console.log('- First Class Price:', enhancedFlight.firstClassPrice);

          // If status needs to be updated, make a separate call to the status endpoint
          if (flightData.status && flightData.status !== flight.status) {
            console.log('=== UPDATING FLIGHT STATUS SEPARATELY ===');
            console.log('Current status:', flight.status);
            console.log('New status:', flightData.status);

            return this.updateFlightStatus(flightData.flightId, flightData.status).pipe(
              map(statusResponse => {
                if (statusResponse.success && statusResponse.data) {
                  console.log('✅ Status updated successfully to:', statusResponse.data.status);
                  // Preserve pricing data in status response
                  const finalFlight: Flight = {
                    ...statusResponse.data,
                    economyPrice: flightData.economyPrice,
                    businessPrice: flightData.businessPrice,
                    firstClassPrice: flightData.firstClassPrice,
                    basePrice: flightData.basePrice,
                    economySeats: flightData.economySeats,
                    businessSeats: flightData.businessSeats,
                    firstClassSeats: flightData.firstClassSeats
                  };
                  return {
                    success: true,
                    message: `Flight updated successfully. Prices and status changed to ${flightData.status}.`,
                    data: finalFlight
                  };
                } else {
                  console.log('⚠️ Flight updated but status update failed');
                  return {
                    success: true,
                    message: 'Flight and prices updated successfully, but status update failed.',
                    data: enhancedFlight
                  };
                }
              }),
              catchError(statusError => {
                console.error('Error updating status:', statusError);
                return of({
                  success: true,
                  message: 'Flight and prices updated successfully, but status update failed.',
                  data: enhancedFlight
                });
              })
            );
          } else {
            // No status change needed
            return of({
              success: true,
              message: 'Flight and prices updated successfully',
              data: enhancedFlight
            });
          }
        }
        return of({ success: false, message: res?.message || 'Failed to update flight' });
      }),
      catchError(err => {
        console.error('Error updating flight:', err);
        return of({ success: false, message: err.error?.message || 'Failed to update flight' });
      })
    );
  }

  deleteFlight(flightId: number): Observable<ApiResponse<void>> {
    // First get the flight details to identify assigned crew
    return this.getFlightById(flightId).pipe(
      switchMap(flightResponse => {
        const assignedCrewIds: number[] = [];

        console.log('=== FLIGHT DELETION PROCESS - CREW EXTRACTION ===');
        console.log('Flight ID:', flightId);
        console.log('Flight response:', JSON.stringify(flightResponse, null, 2));

        if (flightResponse.success && flightResponse.data) {
          const flight = flightResponse.data;
          console.log('Flight data structure:', JSON.stringify(flight, null, 2));
          console.log('Available fields:', Object.keys(flight));

          // Try multiple possible field names for assigned crew
          const possibleCrewFields = [
            'assignedCrew',
            'assigned_crew',
            'crewMembers',
            'crew_members',
            'crew',
            'crewIds',
            'crew_ids'
          ];

          let foundCrewData = null;
          for (const fieldName of possibleCrewFields) {
            if ((flight as any)[fieldName]) {
              foundCrewData = (flight as any)[fieldName];
              console.log(`Found crew data in field '${fieldName}':`, foundCrewData);
              break;
            }
          }

          if (foundCrewData) {
            if (Array.isArray(foundCrewData)) {
              foundCrewData.forEach((crew: any) => {
                console.log('Processing crew member:', crew);

                // Handle different crew object structures
                let crewId = null;
                if (typeof crew === 'number') {
                  crewId = crew;
                } else if (crew && typeof crew === 'object') {
                  crewId = crew.crewId || crew.crew_id || crew.id || crew.memberId;
                }

                if (crewId) {
                  assignedCrewIds.push(crewId);
                  console.log(`✅ Extracted crew ID: ${crewId}`);
                } else {
                  console.log('❌ Could not extract crew ID from:', crew);
                }
              });
            } else {
              console.log('⚠️ Crew data is not an array:', foundCrewData);
            }
          } else {
            console.log('❌ No crew data found in any expected field');
            console.log('Trying to get crew data from backend response directly...');

            // Fallback: Try to get crew assignment info from all flights
            this.getAllFlights(0, 1000).pipe(
              map(flightsResponse => {
                if (flightsResponse.success && flightsResponse.data?.content) {
                  const targetFlight = flightsResponse.data.content.find(f => f.flightId === flightId);
                  if (targetFlight && targetFlight.assignedCrew) {
                    console.log('Found flight in all flights list with crew:', targetFlight.assignedCrew);
                    targetFlight.assignedCrew.forEach((crew: any) => {
                      const crewId = crew.crewId || crew.crew_id || crew.id;
                      if (crewId) {
                        assignedCrewIds.push(crewId);
                      }
                    });
                  }
                }
                return assignedCrewIds;
              })
            );
          }
        }

        console.log('Final assigned crew IDs to free:', assignedCrewIds);

        // If no crew found from flight data, try alternative approach: get all crew and find ASSIGNED ones
        if (assignedCrewIds.length === 0) {
          console.log('No crew found in flight data, checking all crew members for ASSIGNED status...');

          return this.crewService.getAllCrew(0, 1000).pipe(
            switchMap(crewResponse => {
              const assignedCrewMembers: number[] = [];

              if (crewResponse.success && crewResponse.data?.content) {
                crewResponse.data.content.forEach(crew => {
                  if (crew.status === 'ASSIGNED') {
                    assignedCrewMembers.push(crew.crewId);
                    console.log(`Found ASSIGNED crew member: ${crew.crewId} (${crew.name})`);
                  }
                });
              }

              console.log('Found ASSIGNED crew members:', assignedCrewMembers);

              // Now proceed with flight deletion and crew freeing
              return this.http.delete<any>(`${this.baseUrl}/${flightId}`).pipe(
                switchMap(deleteResponse => {
                  if (deleteResponse?.success && assignedCrewMembers.length > 0) {
                    console.log('Flight deleted successfully, now freeing ALL assigned crew members...');

                    // Free all assigned crew members (they might have been assigned to this flight)
                    const crewUpdateRequests = assignedCrewMembers.map(crewId => {
                      console.log(`Attempting to free crew member ${crewId}...`);
                      return this.crewService.updateCrewStatus(crewId, CrewStatus.AVAILABLE).pipe(
                        map(response => {
                          if (response.success) {
                            console.log(`✅ Successfully freed crew member ${crewId}`);
                            return { success: true, crewId, message: response.message };
                          } else {
                            console.error(`❌ Failed to free crew member ${crewId}: ${response.message}`);
                            return { success: false, crewId, message: response.message };
                          }
                        }),
                        catchError(err => {
                          console.error(`❌ Error freeing crew member ${crewId}:`, err);
                          return of({ success: false, crewId, message: err.error?.message || 'Unknown error', error: err });
                        })
                      );
                    });

                    return forkJoin(crewUpdateRequests).pipe(
                      map(crewResults => {
                        const successfulResults = crewResults.filter(result => result.success);
                        const failedResults = crewResults.filter(result => !result.success);

                        console.log('=== CREW FREEING RESULTS ===');
                        console.log(`Successfully freed: ${successfulResults.length} crew members`);
                        console.log(`Failed to free: ${failedResults.length} crew members`);

                        this.removeStoredFlight(flightId);

                        let message = `Flight deleted successfully.`;
                        if (successfulResults.length > 0) {
                          message += ` ${successfulResults.length} crew members have been freed and are now available for assignment.`;
                        }
                        if (failedResults.length > 0) {
                          message += ` Note: ${failedResults.length} crew members could not be automatically freed.`;
                        }

                        return {
                          success: true,
                          message: message,
                          data: undefined
                        };
                      })
                    );
                  } else {
                    console.log('Flight deleted but no assigned crew members found to free');
                    this.removeStoredFlight(flightId);
                    return of({
                      success: !!deleteResponse?.success,
                      message: deleteResponse?.message || 'Flight deleted',
                      data: undefined
                    });
                  }
                })
              );
            })
          );
        }

        // Original logic for when crew IDs are found in flight data
        return this.http.delete<any>(`${this.baseUrl}/${flightId}`).pipe(
          switchMap(deleteResponse => {
            if (deleteResponse?.success && assignedCrewIds.length > 0) {
              console.log('Flight deleted successfully, now freeing crew members...');

              const crewUpdateRequests = assignedCrewIds.map(crewId => {
                console.log(`Attempting to free crew member ${crewId}...`);
                return this.crewService.updateCrewStatus(crewId, CrewStatus.AVAILABLE).pipe(
                  map(response => {
                    if (response.success) {
                      console.log(`✅ Successfully freed crew member ${crewId}`);
                      return { success: true, crewId, message: response.message };
                    } else {
                      console.error(`❌ Failed to free crew member ${crewId}: ${response.message}`);
                      return { success: false, crewId, message: response.message };
                    }
                  }),
                  catchError(err => {
                    console.error(`❌ Error freeing crew member ${crewId}:`, err);
                    return of({ success: false, crewId, message: err.error?.message || 'Unknown error', error: err });
                  })
                );
              });

              return forkJoin(crewUpdateRequests).pipe(
                map(crewResults => {
                  const successfulResults = crewResults.filter(result => result.success);
                  const failedResults = crewResults.filter(result => !result.success);

                  console.log('=== CREW FREEING RESULTS ===');
                  console.log(`Successfully freed: ${successfulResults.length} crew members`);
                  console.log(`Failed to free: ${failedResults.length} crew members`);

                  this.removeStoredFlight(flightId);

                  let message = `Flight deleted successfully.`;
                  if (successfulResults.length > 0) {
                    message += ` ${successfulResults.length} crew members have been freed and are now available for assignment.`;
                  }
                  if (failedResults.length > 0) {
                    message += ` Note: ${failedResults.length} crew members could not be automatically freed and may need manual intervention.`;
                  }

                  return {
                    success: true,
                    message: message,
                    data: undefined
                  };
                })
              );
            } else {
              console.log('Flight deletion completed with no crew to free or deletion failed');
              this.removeStoredFlight(flightId);
              return of({
                success: !!deleteResponse?.success,
                message: deleteResponse?.message || 'Flight deleted',
                data: undefined
              });
            }
          })
        );
      }),
      catchError(err => {
        console.error('Error during flight deletion process:', err);
        this.removeStoredFlight(flightId);
        return of({
          success: false,
          message: err.error?.message || 'Failed to delete flight',
          data: undefined
        });
      })
    );
  }

  updateFlightStatus(flightId: number, status: FlightStatus): Observable<ApiResponse<Flight>> {
    return this.http.put<any>(`${this.baseUrl}/${flightId}/status`, { status }).pipe(
      map(res => {
        if (res?.success && res.flight) {
          return { success: true, message: res.message || 'Status updated', data: this.toFlightModel(res.flight) };
        }
        return { success: false, message: res?.message || 'Failed to update flight status' };
      }),
      catchError(err => of({ success: false, message: err.error?.message || 'Failed to update flight status' }))
    );
  }

  getFlightStatistics(): Observable<ApiResponse<any>> {
    return this.getAllFlights(0, 1000).pipe(
      map(res => {
        const flights = res.data?.content || [];
        const todayStr = new Date().toDateString();
        return {
          success: true,
          data: {
            totalFlights: flights.length,
            activeFlights: flights.filter(f => [FlightStatus.SCHEDULED, FlightStatus.DELAYED].includes(f.status)).length,
            scheduledFlights: flights.filter(f => f.status === FlightStatus.SCHEDULED).length,
            todayFlights: flights.filter(f => new Date(f.departureTime).toDateString() === todayStr).length,
            statusCounts: {
              SCHEDULED: flights.filter(f => f.status === FlightStatus.SCHEDULED).length,
              DELAYED: flights.filter(f => f.status === FlightStatus.DELAYED).length,
              CANCELLED: flights.filter(f => f.status === FlightStatus.CANCELLED).length,
              DEPARTED: flights.filter(f => f.status === FlightStatus.DEPARTED).length,
              ARRIVED: flights.filter(f => f.status === FlightStatus.ARRIVED).length
            }
          }
        };
      }),
      catchError(err => {
        console.warn('Stat calculation fallback:', err);
        return of({ success: true, data: { totalFlights: 0, activeFlights: 0, scheduledFlights: 0, todayFlights: 0, statusCounts: {} } });
      })
    );
  }

  getRecentFlights(limit: number = 5): Observable<ApiResponse<Flight[]>> {
    return this.getAllFlights(0, limit).pipe(
      map(res => ({ success: true, data: res.data?.content || [] })),
      catchError(err => of({ success: true, data: [] }))
    );
  }

  getFlightById(flightId: number): Observable<ApiResponse<Flight>> {
    return this.http.get<any>(`${this.baseUrl}/${flightId}`).pipe(
      map(res => {
        if (res) {
          const flightData = res.flight || res;
          return { success: true, data: this.toFlightModel(flightData) };
        }
        return { success: false, message: 'Flight not found' };
      }),
      catchError(err => {
        console.error('Error fetching flight:', err);
        return of({ success: false, message: err.error?.message || 'Failed to fetch flight' });
      })
    );
  }

  checkFlightNumberAvailability(flightNumber: string): Observable<boolean> {
    const storedFlights = this.getStoredFlights();
    const existsInStorage = storedFlights.some(flight =>
      flight.flightNumber.toLowerCase() === flightNumber.toLowerCase()
    );

    if (existsInStorage) {
      return of(false);
    }

    return this.http.get<any>(`${this.baseUrl}/check-flight-number/${flightNumber}`).pipe(
      map(response => !response.exists),
      catchError(error => {
        if (error.status !== 403) {
          console.warn('Could not check flight number with backend:', error);
        }
        return of(true);
      })
    );
  }

  // Local storage helpers
  private getStoredFlights(): Flight[] {
    try { return JSON.parse(localStorage.getItem('admin_flights') || '[]'); } catch { return []; }
  }

  private storeFlights(flights: Flight[]): void {
    try { localStorage.setItem('admin_flights', JSON.stringify(flights)); } catch {}
  }

  private addStoredFlight(f: Flight): void {
    const list = this.getStoredFlights();
    list.unshift(f);
    this.storeFlights(list);
  }

  private removeStoredFlight(flightId: number): void {
    const flights = this.getStoredFlights().filter(f => f.flightId !== flightId);
    this.storeFlights(flights);
  }

  createFlightWithStorage(data: CreateFlightRequest): Observable<ApiResponse<Flight>> {
    return this.createFlight(data).pipe(
      map(res => {
        if (res.success && res.data) {
          // CRITICAL FIX: Store the original pricing data for later retrieval
          this.pricingService.storePricingData(res.data.flightId, {
            economyPrice: data.economyPrice,
            businessPrice: data.businessPrice,
            firstClassPrice: data.firstClassPrice,
            economySeats: data.economySeats,
            businessSeats: data.businessSeats,
            firstClassSeats: data.firstClassSeats
          });

          // Enhance the flight object with the pricing data for immediate display
          res.data = this.pricingService.enhanceFlightWithStoredPricing(res.data);

          // Fix: Only add to storage if res.data still exists after enhancement
          if (res.data) {
            this.addStoredFlight(res.data);
          }
        }
        return res;
      })
    );
  }
}
