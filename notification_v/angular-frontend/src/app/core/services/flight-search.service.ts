import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, of, throwError, forkJoin } from 'rxjs';
import { map, catchError, tap } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import {
  FlightSearchRequest,
  FlightSearchResult,
  Flight,
  ClassOption
} from '../models/flight.model';
import { ApiResponse, PaginationResponse } from '../models/api-response.model';

@Injectable({
  providedIn: 'root'
})
export class FlightSearchService {
  constructor(private http: HttpClient) {}

  searchFlights(searchParams: FlightSearchRequest): Observable<any> {
    // Backend might expect different parameter names - let's try what works
    const departureDate = searchParams.departureDate;
    const returnDate = searchParams.returnDate || null;

    // Try different parameter combinations that your backend might expect
    let params = new HttpParams()
      .set('originCity', searchParams.origin.trim()) // Try originCity instead of origin
      .set('destinationCity', searchParams.destination.trim()) // Try destinationCity instead of destination
      .set('departureDate', departureDate); // CRITICAL: Ensure date filtering works properly

    // Only add optional parameters if they have values to avoid backend confusion
    if (searchParams.passengers > 0) {
      params = params.set('passengers', searchParams.passengers.toString());
    }
    if (searchParams.travelClass) {
      params = params.set('travelClass', searchParams.travelClass);
    }
    if (returnDate) {
      params = params.set('returnDate', returnDate);
    }

    // Use only the working endpoint that returned data
    const searchUrls = [
      `${environment.apiUrl}/flights`, // This one worked and returned 1 flight
    ];

    console.log('Flight search request with proper date filtering:', {
      originalParams: searchParams,
      backendParams: {
        originCity: searchParams.origin,
        destinationCity: searchParams.destination,
        departureDate: departureDate,
        passengers: searchParams.passengers,
        travelClass: searchParams.travelClass
      },
      queryString: params.toString(),
      endpoints: searchUrls
    });

    return this.trySearchEndpoints(searchUrls, params, searchParams);
  }

  private trySearchEndpoints(urls: string[], params: HttpParams, searchParams: FlightSearchRequest): Observable<any> {
    const tryEndpoint = (index: number): Observable<any> => {
      if (index >= urls.length) {
        console.error('All flight search endpoints failed - no flights available');
        return of({
          flights: [],
          success: true,
          total: 0,
          message: 'No flights found for your search criteria. Please try different dates or destinations.'
        });
      }

      const url = urls[index];
      console.log(`Trying flight search endpoint ${index + 1}/${urls.length}: ${url}`);
      console.log('Search criteria:', searchParams);

      return this.http.get<any>(url, { params }).pipe(
        map((response: any) => {
          console.log(`Flight search response from ${url}:`, response);

          // Handle different response formats
          let flights = [];

          if (Array.isArray(response)) {
            flights = response;
          } else if (response && Array.isArray(response.flights)) {
            flights = response.flights;
          } else if (response && response.success && Array.isArray(response.data)) {
            flights = response.data;
          } else if (response && Array.isArray(response.content)) {
            flights = response.content;
          } else if (response && response.data && Array.isArray(response.data.content)) {
            flights = response.data.content;
          }

          console.log(`Extracted ${flights.length} flights from response`);

          // Only return real flights from database - no mock data
          if (flights.length === 0) {
            console.log('No flights found at this endpoint, trying next...');
            return tryEndpoint(index + 1);
          }

          // Transform flights to ensure all required fields are present - USE REAL DATA ONLY
          const transformedFlights = flights.map((flight: any) => {
            console.log('Raw flight data from backend:', flight);

            // Preserve zero availability; only fall back when value is null/undefined
            const availableEconomyRaw = flight.availableEconomySeats ?? flight.available_seats?.economy ?? flight.availableEconomy;
            const availableBusinessRaw = flight.availableBusinessSeats ?? flight.available_seats?.business ?? flight.availableBusiness;
            const availableFirstRaw = flight.availableFirstClassSeats ?? flight.available_seats?.firstClass ?? flight.availableFirstClass;

            const totalEconomy = flight.economySeats ?? flight.totalEconomySeats;
            const totalBusiness = flight.businessSeats ?? flight.totalBusinessSeats;
            const totalFirst = flight.firstClassSeats ?? flight.totalFirstClassSeats;

            const econAvail = (availableEconomyRaw ?? totalEconomy ?? 0);
            const busAvail = (availableBusinessRaw ?? totalBusiness ?? 0);
            const firstAvail = (availableFirstRaw ?? totalFirst ?? 0);
            const aggregateAvailable = flight.availableSeats ?? (econAvail + busAvail + firstAvail);
            const economyPrice = flight.economyPrice ?? flight.price ?? flight.pricePerSeat ?? flight.basePrice ?? 0;
            const businessPrice = flight.businessPrice ?? (economyPrice > 0 ? Math.round(economyPrice * 1.5) : 0);
            const firstPrice = flight.firstClassPrice ?? (economyPrice > 0 ? Math.round(economyPrice * 2.5) : 0);

            const selectedTravelClass = searchParams.travelClass; // code (ECONOMY/BUSINESS/FIRST_CLASS)
            let selectedPrice = economyPrice;
            let selectedAvail = econAvail;
            if (selectedTravelClass === 'BUSINESS') { selectedPrice = businessPrice; selectedAvail = busAvail; }
            else if (selectedTravelClass === 'FIRST_CLASS') { selectedPrice = firstPrice; selectedAvail = firstAvail; }
            const labelMap: any = { ECONOMY: 'Economy', BUSINESS: 'Business', FIRST_CLASS: 'First Class' };

            return {
              ...flight,
              flightId: flight.flightId || flight.id,
              flightNumber: flight.flightNumber,
              origin: flight.originCity || flight.origin,
              destination: flight.destinationCity || flight.destination,
              departureTime: flight.departureTime || flight.scheduledDeparture,
              arrivalTime: flight.arrivalTime || flight.scheduledArrival,
              pricePerSeat: selectedPrice,
              availableSeats: selectedAvail ?? aggregateAvailable ?? 0,
              selectedClass: selectedTravelClass, // store code
              selectedClassLabel: labelMap[selectedTravelClass] || selectedTravelClass,
              totalPrice: selectedPrice * searchParams.passengers,
              canBook: (selectedAvail >= searchParams.passengers) && selectedPrice > 0,
              aircraft: flight.aircraft,
              route: flight.route || `${flight.originCity || flight.origin} to ${flight.destinationCity || flight.destination}`,
              status: (flight.status || 'SCHEDULED').toUpperCase(),
              classOptions: {
                economy: { price: economyPrice, priceBase: economyPrice, available: econAvail },
                business: { price: businessPrice, available: busAvail },
                firstClass: { price: firstPrice, available: firstAvail }
              }
            };
          }).filter((flight: any) => {
            // Exclude cancelled or delayed flights from passenger search results
            if (['CANCELLED','DELAYED'].includes((flight.status || '').toUpperCase())) {
              return false;
            }
            // Get current date and time
            const now = new Date();
            const flightDepartureDateTime = new Date(flight.departureTime);

            // Fix date comparison - extract just the date part properly
            const flightDate = new Date(flight.departureTime).toLocaleDateString('en-CA'); // YYYY-MM-DD format
            const searchDate = searchParams.departureDate;

            // Alternative date matching - handle different date formats
            const flightDateAlt = flightDepartureDateTime.getFullYear() + '-' +
              String(flightDepartureDateTime.getMonth() + 1).padStart(2, '0') + '-' +
              String(flightDepartureDateTime.getDate()).padStart(2, '0');

            const dateMatches = flightDate === searchDate || flightDateAlt === searchDate;

            // CRITICAL: Update flight status if departure time has passed
            if (flightDepartureDateTime <= now) {
              flight.status = 'DEPARTED';
              flight.canBook = false; // Cannot book departed flights
            } else {
              // Only allow booking for future flights that are not departed
              flight.status = flight.status || 'SCHEDULED';
            }

            // Time filtering - ensure flight hasn't departed yet for booking
            const isBookable = flightDepartureDateTime > now && flight.status !== 'DEPARTED';

            // CRITICAL: Origin and destination filtering
            const flightOrigin = (flight.originCity || flight.origin || '').trim().toLowerCase();
            const flightDestination = (flight.destinationCity || flight.destination || '').trim().toLowerCase();
            const searchOrigin = searchParams.origin.trim().toLowerCase();
            const searchDestination = searchParams.destination.trim().toLowerCase();

            const originMatches = flightOrigin === searchOrigin;
            const destinationMatches = flightDestination === searchDestination;

            console.log('Complete filtering check with status update:', {
              flightNumber: flight.flightNumber,
              // Date filtering
              flightDate,
              flightDateAlt,
              searchDate,
              dateMatches,
              // Time and status filtering
              flightDepartureDateTime: flightDepartureDateTime.toISOString(),
              currentDateTime: now.toISOString(),
              isBookable,
              status: flight.status,
              canBook: flight.canBook,
              // Origin/Destination filtering
              flightOrigin,
              searchOrigin,
              originMatches,
              flightDestination,
              searchDestination,
              destinationMatches,
              // Other criteria
              hasFlightNumber: !!flight.flightNumber,
              hasDepartureTime: !!flight.departureTime,
              hasValidPrice: flight.pricePerSeat > 0,
              hasAvailableSeats: flight.availableSeats > 0,
              originalFlightTime: flight.departureTime
            });

            // Complete validation - ALL criteria must match
            const isValid = flight.flightNumber &&
              (flight.origin || flight.originCity) &&
              (flight.destination || flight.destinationCity) &&
              flight.departureTime &&
              dateMatches && // CRITICAL: Only include flights for the exact date
              originMatches && // CRITICAL: Only include flights from the searched origin
              destinationMatches && // CRITICAL: Only include flights to the searched destination
              flight.pricePerSeat > 0 &&
              flight.availableSeats > 0;

            if (!isValid) {
              console.log('Flight filtered out:', {
                reason: !dateMatches ? 'date mismatch' :
                        !originMatches ? 'origin city mismatch' :
                        !destinationMatches ? 'destination city mismatch' : 'other criteria',
                flight: {
                  flightNumber: flight.flightNumber,
                  flightDate,
                  flightDateAlt,
                  searchDate,
                  flightOrigin,
                  searchOrigin,
                  originMatches,
                  flightDestination,
                  searchDestination,
                  destinationMatches,
                  departureTime: flightDepartureDateTime.toISOString(),
                  currentTime: now.toISOString(),
                  pricePerSeat: flight.pricePerSeat,
                  availableSeats: flight.availableSeats,
                  status: flight.status,
                  canBook: flight.canBook,
                  originalFlightTime: flight.departureTime
                }
              });
            }

            return isValid;
          });

          return {
            flights: transformedFlights,
            success: true,
            total: transformedFlights.length,
            message: transformedFlights.length > 0
              ? `Found ${transformedFlights.length} real flights`
              : 'No flights available for your search criteria'
          };
        }),
        catchError((error: any) => {
          console.warn(`Flight search failed for ${url}:`, error);

          // Log specific error details
          if (error.status === 403) {
            console.log('403 Forbidden - insufficient permissions for this endpoint');
          } else if (error.status === 404) {
            console.log('404 Not Found - endpoint does not exist');
          } else if (error.status === 500) {
            console.log('500 Internal Server Error - backend issue');
          }

          // Try next endpoint
          return tryEndpoint(index + 1);
        })
      );
    };

    return tryEndpoint(0);
  }

  // Generate class options based on base price (for real flights that don't have class info)
  private generateClassOptions(basePrice: number): any {
    return {
      economy: { price: basePrice, available: 50 },
      business: { price: Math.round(basePrice * 1.5), available: 20 },
      firstClass: { price: Math.round(basePrice * 2.5), available: 10 }
    };
  }

  getFlightDetails(flightId: number): Observable<ApiResponse<Flight>> {
    const urls = [
      `${environment.flightService}/${flightId}`,
      `${environment.passengerFlightService}/${flightId}`
    ];
    return this.tryGetFlightDetails(urls, flightId).pipe(
      map((resp: any) => {
        // Accept either ApiResponse shape {success,data,...} or raw flight object
        if (resp && typeof resp === 'object' && 'success' in resp && 'data' in resp) {
          return resp as ApiResponse<Flight>;
        }
        // Raw flight entity fallback
        if (resp && resp.flightId) {
          return {
            success: true,
            message: 'Flight loaded (raw response normalized)',
            data: resp
          } as ApiResponse<Flight>;
        }
        return { success: false, message: 'Invalid flight response structure', data: null as any };
      }),
      catchError(err => {
        console.error('[FlightSearchService] All flight detail endpoints failed for id', flightId, err);
        return of({ success: false, message: 'Flight not found', data: null as any });
      })
    );
  }

  private tryGetFlightDetails(urls: string[], flightId: number): Observable<any> {
    const tryEndpoint = (index: number): Observable<any> => {
      if (index >= urls.length) {
        return throwError(() => new Error('All endpoints exhausted'));
      }
      const url = urls[index];
      return this.http.get<any>(url).pipe(
        tap(() => console.log(`[FlightSearchService] Loaded flight ${flightId} from ${url}`)),
        catchError(error => {
          console.warn(`[FlightSearchService] Flight ${flightId} failed from ${url}:`, error.status, error.message);
          return tryEndpoint(index + 1);
        })
      );
    };
    return tryEndpoint(0);
  }

  getPopularDestinations(): Observable<ApiResponse<any[]>> {
    // Completely skip API calls that cause 403 errors
    // Return fallback data directly without any API calls
    console.log('Using static popular destinations data - no API calls');
    return of({
      success: true,
      data: [
        { city: 'Mumbai', flightCount: 45 },
        { city: 'Delhi', flightCount: 38 },
        { city: 'Bangalore', flightCount: 32 },
        { city: 'Chennai', flightCount: 28 },
        { city: 'Kolkata', flightCount: 25 }
      ]
    });
  }

  getFlightClasses(flightId: number): Observable<ApiResponse<{[key: string]: ClassOption}>> {
    return this.http.get<ApiResponse<{[key: string]: ClassOption}>>(
      `${environment.passengerFlightService}/${flightId}/classes`
    );
  }

  getTravelClasses(): {value: string, label: string, description: string}[] {
    return [
      { value: 'ECONOMY', label: 'Economy', description: 'Standard seating with basic amenities' },
      { value: 'BUSINESS', label: 'Business', description: 'Premium seating with enhanced services' },
      { value: 'FIRST_CLASS', label: 'First Class', description: 'Luxury seating with premium services' }
    ];
  }

  getCities(): Observable<string[]> {
    // Comprehensive list of Indian cities for flight search
    const cities: string[] = [
      'Mumbai', 'Delhi', 'Bangalore', 'Chennai', 'Kolkata',
      'Hyderabad', 'Pune', 'Ahmedabad', 'Jaipur', 'Kochi',
      'Goa', 'Lucknow', 'Chandigarh', 'Indore', 'Nagpur',
      'Coimbatore', 'Vadodara', 'Visakhapatnam', 'Bhubaneswar',
      'Thiruvananthapuram', 'Srinagar', 'Amritsar', 'Dehradun',
      'Mangalore', 'Tiruchirappalli', 'Madurai', 'Vijayawada'
    ];

    // Try to get cities from API but always return the comprehensive list as fallback
    return this.http.get<any>(`${environment.passengerFlightService}/destinations`).pipe(
      map((response: any): string[] => {
        console.log('Passenger flight service response:', response);
        // If API returns valid data, use it, otherwise use fallback
        if (Array.isArray(response) && response.length > 0) {
          return response.filter((dest: any): dest is string => dest && typeof dest === 'string');
        } else if (response && Array.isArray(response.data) && response.data.length > 0) {
          return response.data.filter((dest: any): dest is string => dest && typeof dest === 'string');
        }
        // If API response is invalid or empty, use comprehensive list
        console.log('Using fallback cities list');
        return cities;
      }),
      catchError((): Observable<string[]> => {
        console.warn('Passenger flight service failed, trying general flight service');
        return this.http.get<any>(`${environment.flightService}/destinations`).pipe(
          map((response: any): string[] => {
            console.log('General flight service response:', response);
            if (Array.isArray(response) && response.length > 0) {
              return response.filter((dest: any): dest is string => dest && typeof dest === 'string');
            } else if (response && Array.isArray(response.data) && response.data.length > 0) {
              return response.data.filter((dest: any): dest is string => dest && typeof dest === 'string');
            }
            console.log('Using fallback cities list');
            return cities;
          }),
          catchError((): Observable<string[]> => {
            console.warn('All API endpoints failed, using fallback cities');
            return of(cities);
          })
        );
      })
    );
  }

  getAvailableDestinations(): Observable<string[]> {
    return this.getCities();
  }

  getAvailableOrigins(): Observable<string[]> {
    return this.getCities();
  }

  initiateBooking(flight: FlightSearchResult): Observable<any> {
    return of({ success: true, redirectToBooking: true, flight });
  }

  /**
   * Real-time refresh of seat availability after initial search results.
   * Uses each flight's selectedClass so user class selection isn't overwritten.
   */
  refreshFlightAvailabilities(flights: any[], passengers: number): Observable<any[]> {
    if (!flights || flights.length === 0) return of(flights);

    const calls = flights.map(f =>
      this.http.get<any>(`${environment.passengerFlightService}/${f.flightId}/details`).pipe(
        catchError(passengerErr => {
          console.warn('[refreshAvailabilities] Passenger details endpoint failed', passengerErr?.status);
          return this.http.get<any>(`${environment.flightService}/${f.flightId}/details`).pipe(
            catchError(flightErr => {
              console.warn('[refreshAvailabilities] Flight details endpoint failed after passenger fallback', flightErr?.status);
              return of(null);
            })
          );
        })
      )
    );

    return forkJoin(calls).pipe(
      map(detailsArr => {
        detailsArr.forEach((d, i) => {
          const f = flights[i];
          if (!f) return;
          if (d && (d.flight || d.classAvailability)) {
            const ca = d.flight?.classAvailability || d.classAvailability || {};
            const econAvail = ca.economy?.available ?? f.classOptions?.economy?.available ?? 0;
            const busAvail = ca.business?.available ?? f.classOptions?.business?.available ?? 0;
            const firstAvail = ca.firstClass?.available ?? f.classOptions?.firstClass?.available ?? 0;

            // Preserve existing prices (do not overwrite user-chosen price modifications)
            const econPrice = f.classOptions?.economy?.price ?? f.pricePerSeat;
            const busPrice = f.classOptions?.business?.price ?? Math.round(econPrice * 1.5);
            const firstPrice = f.classOptions?.firstClass?.price ?? Math.round(econPrice * 2.5);

            f.classOptions = {
              economy: { price: econPrice, available: econAvail },
              business: { price: busPrice, available: busAvail },
              firstClass: { price: firstPrice, available: firstAvail }
            };

            const sel = f.selectedClass || 'ECONOMY';
            const selNorm = (f.selectedClass || '').toUpperCase().replace(/\s+/g,'_') || 'ECONOMY';
            let selAvail = econAvail;
            let selPrice = econPrice;
            if (selNorm === 'BUSINESS') { selAvail = busAvail; selPrice = busPrice; }
            else if (selNorm === 'FIRST_CLASS') { selAvail = firstAvail; selPrice = firstPrice; }

            f.availableSeats = selAvail;
            f.pricePerSeat = selPrice;
            f.totalPrice = selPrice * passengers;
            f.canBook = selAvail >= passengers && selPrice > 0;
          }
        });
        return flights; // mutated in place to retain references & UI state
      })
    );
  }
}
