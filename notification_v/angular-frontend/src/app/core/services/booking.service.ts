import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { map, catchError } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import {
  Booking,
  BookingRequest,
  PaymentRequest,
  BookingStatistics,
  BookingStatus,
  PaymentMethod,
  PassengerInfo
} from '../models/booking.model';
import { ApiResponse, PaginationResponse } from '../models/api-response.model';

@Injectable({
  providedIn: 'root'
})
export class BookingService {
  constructor(private http: HttpClient) {}

  generatePaymentReference(prefix: string = 'PAY'): string {
    const rand = Math.random().toString(36).substring(2, 8).toUpperCase();
    return `${prefix}-${Date.now().toString(36).toUpperCase()}-${rand}`;
  }

  generateBookingReference(prefix: string = 'BR'): string {
    const rand = Math.random().toString(36).substring(2, 6).toUpperCase();
    return `${prefix}-${Date.now().toString(36).toUpperCase()}-${rand}`;
  }

  // New Passenger booking endpoint (supports travelClass & seatsBooked) - preferred (returns provisionalId now)
  createPassengerBooking(bookingRequest: BookingRequest): Observable<any> {
    const payload: any = {
      flightId: bookingRequest.flightId,
      passengerName: bookingRequest.passengerName,
      passengerEmail: bookingRequest.passengerEmail,
      passengerPhone: bookingRequest.passengerPhone,
      seatsBooked: bookingRequest.seatsBooked || 1,
      travelClass: bookingRequest.travelClass || 'ECONOMY'
    };
    if (bookingRequest.passengers && bookingRequest.passengers.length>0) {
      payload.passengers = bookingRequest.passengers.map((p,i)=>({ name: p.name, email: p.email, phone: p.phone, seatIndex: i }));
    }
    console.log('[BookingService] Creating provisional passenger booking:', payload);
    return this.http.post<any>(`${environment.passengerBookingService}/book`, payload).pipe(
      catchError(error => {
        console.error('[BookingService] Provisional booking failed:', error);
        throw error;
      })
    );
  }

  // Pay & confirm provisional booking
  processProvisionalPayment(provisionalId: string, paymentRequest: PaymentRequest): Observable<any> {
    return this.http.post<any>(`${environment.passengerBookingService}/provisional/${provisionalId}/payment`, paymentRequest).pipe(
      catchError(error => {
        console.error('[BookingService] Provisional payment failed:', error);
        throw error;
      })
    );
  }

  // Epic 4 Multi-Class Booking with Payment Processing
  createBooking(bookingRequest: BookingRequest): Observable<ApiResponse<Booking>> {
    console.log('Creating booking with request (legacy endpoint):', bookingRequest);

    // Legacy endpoint expects seatsRequested (not seatsBooked) and ignores travelClass
    const legacyPayload: any = {
      flightId: bookingRequest.flightId,
      passengerName: bookingRequest.passengerName,
      passengerEmail: bookingRequest.passengerEmail,
      passengerPhone: bookingRequest.passengerPhone,
      seatsRequested: (bookingRequest as any).seatsBooked || (bookingRequest as any).seatsRequested || 1
    };

    return this.http.post<ApiResponse<Booking>>(
      `${environment.bookingService}`,
      legacyPayload
    ).pipe(
      map((response: ApiResponse<Booking>) => {
        console.log('Booking creation response (legacy):', response);
        if (response.success) {
          console.log('Legacy booking created successfully');
        }
        return response;
      }),
      catchError((error: any) => {
        console.error('Legacy booking creation failed:', error);
        throw error;
      })
    );
  }

  processPayment(bookingId: number, paymentRequest: PaymentRequest): Observable<ApiResponse<Booking>> {
    return this.http.post<ApiResponse<Booking>>(
      `${environment.bookingService}/${bookingId}/payment`,
      paymentRequest
    );
  }

  processPassengerPayment(bookingId: number, paymentRequest: PaymentRequest): Observable<any> {
    return this.http.post<any>(
      `${environment.passengerBookingService}/${bookingId}/payment`,
      paymentRequest
    );
  }

  cancelBooking(bookingId: number): Observable<ApiResponse<Booking>> {
    return this.http.post<ApiResponse<Booking>>(
      `${environment.bookingService}/${bookingId}/cancel`,
      {}
    );
  }

  cancelPassengerBooking(bookingId: number): Observable<any> {
    return this.http.post<any>(`${environment.passengerBookingService}/${bookingId}/cancel`, {}).pipe(
      map(resp => resp),
      catchError(err => {
        console.error('Passenger booking cancel failed:', err);
        throw err;
      })
    );
  }

  getBookingHistory(
    page: number = 0,
    size: number = 10,
    sortBy: string = 'bookingDate',
    sortDir: string = 'desc',
    status?: BookingStatus
  ): Observable<ApiResponse<PaginationResponse<Booking>>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sortBy', sortBy)
      .set('sortDir', sortDir);

    if (status) {
      params = params.set('status', status);
    }

    return this.http.get<ApiResponse<PaginationResponse<Booking>>>(
      `${environment.bookingService}/history`,
      { params }
    );
  }

  getPassengerBookingHistory(
    page: number = 0,
    size: number = 10,
    sortBy: string = 'bookingDate',
    sortDir: string = 'desc',
    status?: BookingStatus
  ): Observable<any> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sortBy', sortBy)
      .set('sortDir', sortDir);
    if (status) params = params.set('status', status);
    return this.http.get<any>(`${environment.passengerBookingService}/history`, { params }).pipe(
      map(resp => {
        if (resp?.success) {
          return {
            success: true,
            data: {
              content: resp.bookings || [],
              totalElements: resp.totalElements || (resp.bookings?.length || 0),
              totalPages: resp.totalPages || 1,
              currentPage: resp.currentPage || page,
              size: resp.size || size
            }
          };
        }
        return { success: false, message: resp?.message || 'Failed to load booking history', data: { content: [] } };
      }),
      catchError(err => {
        console.error('Passenger booking history load failed:', err);
        return of({ success: false, message: 'Error loading booking history', data: { content: [] } });
      })
    );
  }

  getBookingDetails(bookingId: number): Observable<ApiResponse<Booking>> {
    return this.http.get<ApiResponse<Booking>>(
      `${environment.bookingService}/${bookingId}`
    );
  }

  // Enhanced statistics method for passenger dashboard
  getBookingStatistics(): Observable<ApiResponse<BookingStatistics>> {
    return this.http.get<any>(`${environment.passengerBookingService}/statistics`).pipe(
      map((resp: any) => {
        if (resp?.success) {
          const stats = resp.statistics || resp.data;
          return { success: true, data: stats } as any;
        }
        return { success: false, message: resp?.message || 'Failed to load statistics', data: null } as any;
      }),
      catchError((error: any) => {
        console.error('Booking statistics load failed:', error);
        throw error;
      })
    );
  }

  // Download travel history as PDF
  downloadTravelHistory(): Observable<Blob> {
    return this.http.get(`${environment.bookingService}/travel-history/download`, {
      responseType: 'blob'
    });
  }

  // Get user bookings using existing endpoint
  getUserBookings(): Observable<ApiResponse<Booking[]>> {
    return this.getBookingHistory(0, 10, 'bookingDate', 'desc').pipe(
      map((response: any) => ({
        success: true,
        data: response.data?.content || response.bookings || []
      }))
    );
  }

  // Flight search methods
  searchFlights(origin: string, destination: string, departureDate?: string): Observable<any> {
    let params = new HttpParams()
      .set('origin', origin)
      .set('destination', destination);

    if (departureDate) {
      params = params.set('departureDate', departureDate);
    }

    return this.http.get(`${environment.bookingService}/search/flights`, { params });
  }

  getAvailableDestinations(): Observable<string[]> {
    return this.http.get<string[]>(`${environment.bookingService}/destinations`);
  }

  getAvailableOrigins(): Observable<string[]> {
    return this.http.get<string[]>(`${environment.bookingService}/origins`);
  }

  // Payment methods
  getPaymentMethods(): any[] {
    return [
      { value: PaymentMethod.CREDIT_CARD, label: 'Credit Card', icon: 'fas fa-credit-card' },
      { value: PaymentMethod.DEBIT_CARD, label: 'Debit Card', icon: 'fas fa-credit-card' },
      { value: PaymentMethod.NET_BANKING, label: 'Net Banking', icon: 'fas fa-university' },
      { value: PaymentMethod.UPI, label: 'UPI', icon: 'fas fa-mobile-alt' },
      { value: PaymentMethod.DIGITAL_WALLET, label: 'Digital Wallet', icon: 'fas fa-wallet' }
    ];
  }

  // Travel classes
  getTravelClasses(): any[] {
    return [
      { value: 'ECONOMY', label: 'Economy', description: 'Standard seating with basic amenities' },
      { value: 'BUSINESS', label: 'Business', description: 'Premium seating with enhanced services' },
      { value: 'FIRST_CLASS', label: 'First Class', description: 'Luxury seating with premium services' }
    ];
  }

  // Get booking by reference number
  getBookingByReference(reference: string): Observable<ApiResponse<Booking>> {
    return this.http.get<ApiResponse<Booking>>(
      `${environment.bookingService}/reference/${reference}`
    );
  }

  // Update booking status (for admin use)
  updateBookingStatus(bookingId: number, status: BookingStatus): Observable<ApiResponse<Booking>> {
    return this.http.patch<ApiResponse<Booking>>(
      `${environment.bookingService}/${bookingId}/status`,
      { status }
    );
  }

  // Check if booking can be cancelled
  canCancelBooking(booking: Booking): boolean {
    if (booking.bookingStatus !== 'CONFIRMED') return false;
    if (!booking.flightDetails?.departureTime) return false;

    const departureTime = new Date(booking.flightDetails.departureTime);
    const now = new Date();
    const hoursUntilDeparture = (departureTime.getTime() - now.getTime()) / (1000 * 60 * 60);

    return hoursUntilDeparture > 24; // Can cancel up to 24 hours before departure
  }

  // Calculate refund amount
  calculateRefundAmount(booking: Booking): number {
    if (!this.canCancelBooking(booking)) return 0;

    const departureTime = new Date(booking.flightDetails?.departureTime || '');
    const now = new Date();
    const hoursUntilDeparture = (departureTime.getTime() - now.getTime()) / (1000 * 60 * 60);

    // Refund policy: 100% if > 48 hours, 75% if 24-48 hours, 0% if < 24 hours
    if (hoursUntilDeparture > 48) {
      return booking.totalAmount;
    } else if (hoursUntilDeparture > 24) {
      return booking.totalAmount * 0.75;
    }

    return 0;
  }

  // Format price utility method
  formatPrice(amount: number): string {
    return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 }).format(amount || 0);
  }

  // Real-time seat availability check before booking
  checkSeatAvailability(flightId: number, passengers: number, travelClass: string): Observable<ApiResponse<{available: boolean, remainingSeats: number}>> {
    const params = new HttpParams()
      .set('passengers', passengers.toString())
      .set('travelClass', travelClass);

    return this.http.get<ApiResponse<{available: boolean, remainingSeats: number}>>(
      `${environment.flightService}/${flightId}/availability`,
      { params }
    ).pipe(
      catchError((error: any) => {
        console.error('Seat availability check failed:', error);
        // Return unavailable if check fails
        return of({
          success: false,
          message: 'Unable to check seat availability',
          data: { available: false, remainingSeats: 0 }
        });
      })
    );
  }

  // Lock seats temporarily during booking process
  lockSeats(flightId: number, passengers: number, travelClass: string): Observable<ApiResponse<{lockId: string, expiresAt: string}>> {
    const lockRequest = {
      flightId,
      passengers,
      travelClass,
      lockDurationMinutes: 10 // 10 minute lock
    };

    return this.http.post<ApiResponse<{lockId: string, expiresAt: string}>>(
      `${environment.bookingService}/lock-seats`,
      lockRequest
    );
  }

  // Release seat lock if booking is cancelled
  releaseSeatLock(lockId: string): Observable<ApiResponse<void>> {
    return this.http.delete<ApiResponse<void>>(
      `${environment.bookingService}/lock-seats/${lockId}`
    );
  }

  createLocalBooking(request: BookingRequest, unitPrice: number): Observable<any> {
    const seats = request.seatsBooked || 1;
    const baseTotal = unitPrice * seats;
    const gstRate = this.computeGstRate(request.travelClass || 'ECONOMY');
    const gstAmount = +(baseTotal * gstRate).toFixed(2);
    const convenienceFee = 350; // flat per booking
    const total = +(baseTotal + gstAmount + convenienceFee).toFixed(2);
    const mock = {
      success: true,
      message: 'Local booking (not persisted)',
      booking: {
        bookingId: -1,
        bookingReference: this.generateBookingReference(),
        flightId: request.flightId,
        passengerName: request.passengerName,
        passengerEmail: request.passengerEmail,
        passengerPhone: request.passengerPhone,
        seatsBooked: request.seatsBooked,
        travelClass: request.travelClass,
        unitPrice: unitPrice,
        totalAmount: total,
        convenienceFee,
        gstAmount,
        bookingStatus: 'PENDING_PAYMENT',
        paymentStatus: 'PENDING',
        bookingDate: new Date().toISOString()
      }
    };
    return of(mock);
  }

  private computeGstRate(travelClass: string): number {
    switch ((travelClass || '').toUpperCase()) {
      case 'BUSINESS':
      case 'FIRST_CLASS': return 0.18;
      case 'ECONOMY':
      default: return 0.05;
    }
  }

  getPassengerBookingDetails(bookingId: number): Observable<any> {
    return this.http.get<any>(`${environment.passengerBookingService}/${bookingId}`).pipe(
      map(resp => resp),
      catchError(err => {
        console.error('Passenger booking details load failed:', err);
        throw err;
      })
    );
  }

downloadPassengerTicket(bookingId: number): Observable<Blob> {
    return this.http.get(`${environment.passengerBookingService}/${bookingId}/ticket`, {
      responseType: 'blob'
    }).pipe(
      catchError(err => {
        console.error('E-ticket download failed:', err);
        throw err;
      })
    );
  }

  getAdminFlightBookings(flightId: number): Observable<any> {
    return this.http.get<any>(`${environment.bookingService}/admin/flight/${flightId}`).pipe(
      map(resp => {
        if (resp?.success) {
          const bookingsRaw = resp.bookings || [];
          const bookings: Booking[] = bookingsRaw.map((b: any) => ({
            bookingId: b.bookingId,
            bookingReference: b.bookingReference,
            userId: b.userId,
            flightId: b.flightId,
            passengerName: b.passengerName,
            passengerEmail: b.passengerEmail,
            passengerPhone: b.passengerPhone,
            seatsBooked: b.seatsBooked,
            passengerCount: b.passengerCount || b.seatsBooked,
            passengers: b.passengers || [],
            travelClass: b.travelClass,
            unitPrice: b.unitPrice,
            totalAmount: b.totalAmount,
            convenienceFee: b.convenienceFee ?? 350,
            gstAmount: b.gstAmount ?? 0,
            bookingStatus: b.bookingStatus,
            paymentStatus: b.paymentStatus,
            bookingDate: b.bookingDate,
            cancelledAt: b.cancelledAt,
            flightDetails: b.flightNumber ? {
              flightNumber: b.flightNumber,
              route: `${b.originCity || ''} → ${b.destinationCity || ''}`.trim(),
              departureTime: b.departureTime,
              arrivalTime: b.arrivalTime,
              delayMinutes: b.delayMinutes
            } : undefined
          }));
          return { success: true, flightId: resp.flightId, count: resp.count, bookings };
        }
        return { success: false, message: resp?.message || 'Failed to load flight bookings', bookings: [] };
      }),
      catchError(err => {
        console.error('[BookingService] Admin flight bookings load failed:', err);
        return of({ success: false, message: 'Error loading flight bookings', bookings: [] });
      })
    );
  }
}
