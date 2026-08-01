import { Component, OnInit, ChangeDetectionStrategy, OnDestroy, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, Router } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { BookingService } from '../../../core/services/booking.service';
import { NotificationService } from '../../../core/services/notification.service';
import { LoadingService } from '../../../core/services/loading.service';
import { User } from '../../../core/models/user.model';
import { Booking } from '../../../core/models/booking.model';
import { Flight } from '../../../core/models/flight.model';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';
import { Subject, takeUntil } from 'rxjs';

interface PassengerStats {
  totalBookings: number;
  confirmedBookings: number;
  totalAmountSpent: number; // Only CONFIRMED bookings aggregated
  upcomingFlights: number;
  frequentDestination: string; // kept for future use
}

interface PopularDestination {
  city: string;
  airportCode: string;
  flightCount: number;
  averagePrice: number;
  imageUrl?: string;
}

@Component({
  selector: 'app-passenger-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="passenger-dashboard">
      <!-- Profile modal removed here; navbar hosts profile -->
      <div class="container">
        <div class="dashboard-header">
          <div class="welcome-section">
            <h1>Welcome back, {{ currentUser?.firstName }}!</h1>
            <p *ngIf="currentUser">Ready for your next adventure? Explore flights and manage your bookings.</p>
          </div>
          <div class="header-actions">
            <!-- Removed inline Profile button; profile accessible via navbar -->
            <button class="btn btn-outline-primary" (click)="refreshDashboard()">
              <i class="fas fa-sync me-2"></i>Refresh Data
            </button>
          </div>
        </div>

        <!-- Loading State -->
        <div *ngIf="loading" class="loading-section">
          <div class="loading-spinner">
            <div class="spinner-border"></div>
            <p>Loading your travel data...</p>
            <div class="mt-3 small text-muted">
              Stats: {{debugLoads.stats}} | Recent: {{debugLoads.recent}} | Upcoming: {{debugLoads.upcoming}} | Popular: {{debugLoads.popular}}
            </div>
            <div *ngIf="debugErrors.length" class="text-danger small">
              Errors: {{ debugErrors.join(', ') }}
            </div>
          </div>
        </div>

        <!-- Error State -->
        <div *ngIf="errorMessage && !loading" class="error-section">
          <div class="alert alert-warning">
            <i class="fas fa-exclamation-triangle me-2"></i>
            {{ errorMessage }}
            <button class="btn btn-sm btn-outline-primary ms-2" (click)="refreshDashboard()">
              Try Again
            </button>
          </div>
        </div>

        <!-- Metrics Grid -->
        <div class="metrics-grid" *ngIf="!loading && statistics">
          <!-- Total Bookings -->
          <div class="metric-card primary"
               (click)="navigateToBookings()"
               tabindex="0"
               role="button">
            <div class="metric-header">
              <h3>Total Trips</h3>
              <i class="fas fa-plane metric-icon"></i>
            </div>
            <div class="metric-body">
              <div class="metric-value">{{ statistics.totalBookings }}</div>
              <div class="metric-label">Flight Bookings</div>
              <div class="metric-details">
                <span class="detail-item">
                  <i class="fas fa-check-circle text-success"></i>
                  {{ statistics.confirmedBookings }} Confirmed
                </span>
              </div>
            </div>
          </div>

          <!-- Amount Spent -->
          <div class="metric-card success">
            <div class="metric-header">
              <h3>Total Spent</h3>
              <i class="fas fa-rupee-sign metric-icon"></i>
            </div>
            <div class="metric-body">
              <div class="metric-value">{{ formattedTotalSpent }}</div>
              <div class="metric-label">Confirmed Only</div>
              <div class="metric-details">
                <span class="detail-item">
                  <i class="fas fa-chart-line text-success"></i>
                  Avg: {{ formattedAverageSpent }} / trip
                </span>
              </div>
            </div>
          </div>
        </div>

        <!-- Recent Bookings Preview -->
        <div class="bookings-preview" *ngIf="!loading && recentBookings.length > 0">
          <div class="section-header">
            <h2>Recent Bookings</h2>
            <button class="btn btn-link" (click)="navigateToBookings()">View All</button>
          </div>
          <div class="booking-mini-grid">
            <div class="mini-card" *ngFor="let b of recentBookings" (click)="viewBookingDetails(b.bookingId)" role="button" tabindex="0">
              <div class="mini-top">
                <span class="ref">{{ b.bookingReference }}</span>
                <span class="status" [ngClass]="b.bookingStatus.toLowerCase()">{{ b.bookingStatus }}</span>
              </div>
              <div class="route" *ngIf="b.flightDetails">{{ b.flightDetails.route }}</div>
              <div class="meta-row">
                <span class="date">{{ b.bookingDate | date:'mediumDate' }}</span>
                <span class="amount">{{ formatPrice(b.totalAmount) }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- Empty State -->
        <div class="empty-state" *ngIf="!loading && (!statistics || statistics.totalBookings === 0)">
          <div class="empty-content">
            <i class="fas fa-plane-departure empty-icon"></i>
            <h3>Welcome to Air Travel!</h3>
            <p>You haven't made any bookings yet. Start your journey by searching for flights.</p>
            <button class="btn btn-primary btn-lg" routerLink="/passenger/search">
              <i class="fas fa-search me-2"></i>Search Your First Flight
            </button>
          </div>
        </div>
      </div>
    </div>
  `,
  styleUrl: './passenger-dashboard.component.scss'
})
export class PassengerDashboardComponent implements OnInit, OnDestroy {
  // removed @ViewChild
  currentUser: User | null = null;
  statistics: PassengerStats | null = null;
  recentBookings: Booking[] = [];
  upcomingFlights: Flight[] = [];
  popularDestinations: PopularDestination[] = [];
  loading = false;
  errorMessage = '';
  private currentTimestamp = Date.now();
  private currentDate = new Date();

  // Cache formatted values to prevent infinite change detection
  formattedTotalSpent = '';
  formattedAverageSpent = '';
  formattedMilesTraveled = ''; // deprecated (left for backward compatibility but unused)
  formattedMemberSince = ''; // deprecated
  daysSinceMember = 0; // deprecated
  averageSpentPerTrip = 0;

  // Subject to manage unsubscription on component destroy
  private destroy$ = new Subject<void>();

  // debug info
  debugLoads = { stats: false, recent: false, upcoming: false, popular: false };
  debugErrors: string[] = [];

  private upcomingRefreshInterval: any; // interval handle for refreshing upcoming flights

  // shared cache for statistics & upcoming
  private cachedBookings: any[] = [];

  constructor(
    private authService: AuthService,
    private bookingService: BookingService,
    private notificationService: NotificationService,
    private loadingService: LoadingService,
    private router: Router,
    private http: HttpClient,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadUserData();
    // Auto trigger first refresh so data appears without manual click
    setTimeout(() => this.refreshDashboard(), 0);
    // periodic recalculation each minute to keep upcoming accurate without manual refresh
    this.upcomingRefreshInterval = setInterval(() => this.recalculateUpcomingFromCache(), 60000);
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
    if (this.upcomingRefreshInterval) { clearInterval(this.upcomingRefreshInterval); }
  }

  trackByBookingId(index: number, booking: Booking): number {
    return booking.bookingId;
  }

  loadUserData(): void {
    this.authService.currentUser$.pipe(takeUntil(this.destroy$)).subscribe((user: any) => {
      this.currentUser = user;
      this.calculateFormattedValues();
    });
  }

  // Calculate all formatted values once when statistics change
  private calculateFormattedValues(): void {
    if (this.statistics) {
      // Average per confirmed booking only
      const confirmedCount = this.statistics.confirmedBookings || 0;
      this.averageSpentPerTrip = confirmedCount > 0 ? this.statistics.totalAmountSpent / confirmedCount : 0;
      this.formattedTotalSpent = this.formatPrice(this.statistics.totalAmountSpent || 0);
      this.formattedAverageSpent = this.formatPrice(this.averageSpentPerTrip);
    } else {
      this.averageSpentPerTrip = 0;
      this.formattedTotalSpent = this.formatPrice(0);
      this.formattedAverageSpent = this.formatPrice(0);
    }
  }

  refreshDashboard(): void {
    // Update temporal references at start of each refresh so date comparisons stay current
    this.currentTimestamp = Date.now();
    this.currentDate = new Date();
    this.loading = true;
    this.errorMessage = '';
    console.log('[Dashboard] Refresh start');
    this.debugLoads = { stats: false, recent: false, upcoming: false, popular: false };
    this.debugErrors = [];

    this.notificationService.showInfo('Refreshing dashboard data...');

    // Safety timeout: ensure spinner clears even if a promise never resolves
    const safetyTimer = setTimeout(() => {
      if (this.loading) {
        console.warn('[Dashboard] Safety timeout hit. Forcing loading=false.');
        this.loading = false;
        this.errorMessage = this.errorMessage || 'Some data took too long to load.';
        this.cdr.markForCheck();
      }
    }, 15000);

    Promise.all([
      this.loadStatistics(),
      this.loadRecentBookings(),
      this.loadUpcomingFlights(),
      this.loadPopularDestinations()
    ]).then(() => {
      console.log('[Dashboard] All data promises resolved');
      this.notificationService.showSuccess('Dashboard data refreshed successfully!');
    }).catch((error) => {
      console.error('[Dashboard] One or more data loads failed', error);
      this.notificationService.showError('Failed to refresh some dashboard data.');
      this.errorMessage = 'Some data could not be loaded. Please try again.';
    }).finally(() => {
      clearTimeout(safetyTimer);
      this.loading = false;
      console.log('[Dashboard] Refresh finished, loading set to false');
      this.cdr.markForCheck();
    });
  }

  // Helper to normalize booking history shapes from different endpoints
  private extractBookings(resp: any): any[] {
    if (!resp) return [];
    if (Array.isArray(resp)) return resp;
    if (Array.isArray(resp.bookings)) return resp.bookings; // passenger history shape
    if (Array.isArray(resp.content)) return resp.content;   // paginated shape
    if (resp.data) {
      if (Array.isArray(resp.data.bookings)) return resp.data.bookings;
      if (Array.isArray(resp.data.content)) return resp.data.content;
    }
    return [];
  }

  // Route splitter supporting both "A to B" and "A → B" formats
  private splitRoute(route: string): { origin: string; destination: string } {
    if (!route) return { origin: '', destination: '' };
    if (route.includes(' to ')) { const [o, d] = route.split(' to '); return { origin: o || '', destination: d || '' }; }
    if (route.includes(' → ')) { const [o, d] = route.split(' → '); return { origin: o || '', destination: d || '' }; }
    return { origin: '', destination: '' };
  }

  // Calculate total miles using a static distance map with arrow/"to" support
  private calculateTotalMiles(bookings: any[]): number {
    const cityDistances: { [key: string]: number } = {
      'Mumbai-Delhi': 1138,'Delhi-Mumbai': 1138,
      'Mumbai-Bangalore': 843,'Bangalore-Mumbai': 843,
      'Delhi-Bangalore': 1738,'Bangalore-Delhi': 1738,
      'Mumbai-Chennai': 1035,'Chennai-Mumbai': 1035,
      'Delhi-Chennai': 1759,'Chennai-Delhi': 1759,
      'Mumbai-Kolkata': 1667,'Kolkata-Mumbai': 1667,
      'Delhi-Kolkata': 1318,'Kolkata-Delhi': 1318,
      'Mumbai-Hyderabad': 624,'Hyderabad-Mumbai': 624,
      'Delhi-Hyderabad': 1260,'Hyderabad-Delhi': 1260,
      'Mumbai-Pune': 93,'Pune-Mumbai': 93,
      'Delhi-Goa': 1402,'Goa-Delhi': 1402,
      'Mumbai-Goa': 434,'Goa-Mumbai': 434
    };
    let total = 0;
    for (const b of bookings) {
      if (b.bookingStatus === 'CONFIRMED' && b.flightDetails?.route) {
        const parts = this.splitRoute(b.flightDetails.route);
        const key = `${parts.origin}-${parts.destination}`;
        total += cityDistances[key] || 500; // default fallback
      }
    }
    return total;
  }

  private loadStatistics(): Promise<void> {
    return new Promise((resolve) => {
      this.http.get<any>(`${environment.bookingService}/history`).subscribe({
        next: (response: any) => {
          const bookings = this.extractBookings(response);
          this.cachedBookings = bookings; // cache once
          if (bookings.length) {
            const confirmedBookings = bookings.filter(b => b.bookingStatus === 'CONFIRMED');
            const totalAmountConfirmed = confirmedBookings.reduce((sum, b) => sum + (b.totalAmount || 0), 0);
            const upcomingFlights = this.countUpcoming(confirmedBookings);
            const destinations = confirmedBookings
              .filter(b => b.flightDetails?.route)
              .map(b => this.splitRoute(b.flightDetails.route).destination)
              .filter(dest => dest);
            const destinationCounts = destinations.reduce((acc: any, dest: string) => { acc[dest] = (acc[dest] || 0) + 1; return acc; }, {} as any);
            const frequentDestination = Object.keys(destinationCounts).length > 0 ? Object.keys(destinationCounts).reduce((a, b) => destinationCounts[a] > destinationCounts[b] ? a : b) : '';
            this.statistics = {
              totalBookings: bookings.length,
              confirmedBookings: confirmedBookings.length,
              totalAmountSpent: totalAmountConfirmed,
              upcomingFlights,
              frequentDestination
            };
          } else {
            this.statistics = { totalBookings: 0, confirmedBookings: 0, totalAmountSpent: 0, upcomingFlights: 0, frequentDestination: '' };
          }
          // Also derive upcomingFlights list now from cache (single source)
          this.deriveUpcomingFromCache();
          this.calculateFormattedValues();
          this.debugLoads.stats = true;
          this.cdr.markForCheck();
          resolve();
        },
        error: () => {
          this.cachedBookings = [];
          this.statistics = { totalBookings: 0, confirmedBookings: 0, totalAmountSpent: 0, upcomingFlights: 0, frequentDestination: '' };
          this.calculateFormattedValues();
          this.debugLoads.stats = true;
          this.debugErrors.push('stats');
          this.cdr.markForCheck();
          resolve();
        }
      });
    });
  }

  private loadUpcomingFlights(): Promise<void> {
    // If statistics already loaded (cache present) just derive without extra call
    if (this.cachedBookings.length) {
      return new Promise(resolve => {
        this.deriveUpcomingFromCache();
        this.debugLoads.upcoming = true;
        this.cdr.markForCheck();
        resolve();
      });
    }
    // Fallback: fetch (first load path when stats not yet fetched)
    return new Promise((resolve) => {
      this.http.get<any>(`${environment.bookingService}/history`).subscribe({
        next: (response: any) => {
          this.cachedBookings = this.extractBookings(response);
          this.deriveUpcomingFromCache();
          this.debugLoads.upcoming = true;
          this.calculateFormattedValues();
          this.cdr.markForCheck();
          resolve();
        },
        error: (error: any) => {
          console.error('[Dashboard] loadUpcomingFlights error', error);
          this.upcomingFlights = [];
          if (this.statistics) { this.statistics.upcomingFlights = 0; }
          this.debugLoads.upcoming = true;
          this.debugErrors.push('upcoming:' + (error?.status || 'err'));
          this.cdr.markForCheck();
          resolve();
        }
      });
    });
  }

  private loadRecentBookings(): Promise<void> {
    return new Promise((resolve) => {
      this.bookingService.getPassengerBookingHistory(0, 10, 'bookingDate', 'desc').subscribe({
        next: (resp) => {
          if (resp.success && resp.data?.content) {
            this.recentBookings = resp.data.content
              .sort((a: any, b: any) => new Date(b.bookingDate).getTime() - new Date(a.bookingDate).getTime())
              .slice(0, 5);
          } else {
            this.recentBookings = [];
          }
          this.debugLoads.recent = true;
          this.cdr.markForCheck();
          resolve();
        },
        error: () => { this.recentBookings = []; this.debugLoads.recent = true; this.debugErrors.push('recent'); this.cdr.markForCheck(); resolve(); }
      });
    });
  }

  // Restored: popular destinations loader (currently using fallback data)
  private loadPopularDestinations(): Promise<void> {
    return new Promise(resolve => {
      // TODO: replace with backend call when endpoint available
      this.popularDestinations = this.getFallbackDestinations();
      this.debugLoads.popular = true;
      this.cdr.markForCheck();
      resolve();
    });
  }

  private getFallbackDestinations(): PopularDestination[] {
    return [
      { city: 'Mumbai', airportCode: 'BOM', flightCount: 45, averagePrice: 8500 },
      { city: 'Delhi', airportCode: 'DEL', flightCount: 38, averagePrice: 7200 },
      { city: 'Bangalore', airportCode: 'BLR', flightCount: 32, averagePrice: 6800 },
      { city: 'Chennai', airportCode: 'MAA', flightCount: 28, averagePrice: 7500 },
      { city: 'Kolkata', airportCode: 'CCU', flightCount: 25, averagePrice: 6200 }
    ];
  }

  navigateToBookings(): void {
    this.router.navigate(['/passenger/bookings']);
  }

  viewBookingDetails(bookingId: number): void {
    this.router.navigate(['/passenger/bookings', bookingId.toString()]);
  }

  cancelBooking(bookingId: number): void {
    this.loadingService.show();
    // Use general booking service endpoint for cancelling bookings
    this.http.post<any>(`${environment.bookingService}/${bookingId}/cancel`, {}).subscribe({
      next: () => {
        this.notificationService.showSuccess('Booking cancelled successfully');
        this.refreshDashboard();
      },
      error: (error: any) => {
        console.error('Error cancelling booking:', error);
        this.notificationService.showError('Failed to cancel booking');
      },
      complete: () => {
        this.loadingService.hide();
      }
    });
  }

  downloadTravelHistory(): void {
    this.loadingService.show();
    // Use general booking service endpoint for downloading travel history
    this.http.get(`${environment.bookingService}/travel-history/download`, {
      responseType: 'blob'
    }).subscribe({
      next: (response) => {
        const blob = new Blob([response], { type: 'application/pdf' });
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `travel_history_${this.currentUser?.id}.pdf`;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        this.notificationService.showSuccess('Travel history downloaded');
      },
      error: (error: any) => {
        console.error('Error downloading travel history:', error);
        this.notificationService.showError('Failed to download travel history');
      },
      complete: () => {
        this.loadingService.hide();
      }
    });
  }

  // Formatting helpers (restored)
  formatPrice(amount: number): string {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0
    }).format(amount || 0);
  }

  formatDate(dateString: string): string {
    const options: Intl.DateTimeFormatOptions = { day: 'numeric', month: 'short', year: 'numeric' };
    return new Date(dateString).toLocaleDateString('en-IN', options);
  }

  formatNumber(value: number): string {
    return new Intl.NumberFormat('en-IN', { minimumFractionDigits: 0, maximumFractionDigits: 0 }).format(value || 0);
  }

  icon(type: string): string {
    switch (type) {
      case 'FLIGHT_DELAYED': return 'fas fa-clock';
      case 'FLIGHT_CANCELLED': return 'fas fa-ban';
      case 'BOOKING_CONFIRMED': return 'fas fa-check-circle';
      case 'BOOKING_CANCELLED': return 'fas fa-times-circle';
      default: return 'fas fa-info-circle';
    }
  }

  iconClass(type: string): string {
    switch (type) {
      case 'FLIGHT_DELAYED': return 'delay';
      case 'FLIGHT_CANCELLED': return 'cancel';
      case 'BOOKING_CONFIRMED': return 'confirm';
      case 'BOOKING_CANCELLED': return 'cancel';
      default: return 'info';
    }
  }

  relativeTime(iso: string): string {
    const dt = new Date(iso).getTime();
    const diff = Date.now() - dt;
    const sec = Math.floor(diff / 1000);
    if (sec < 60) return sec + 's ago';
    const min = Math.floor(sec / 60); if (min < 60) return min + 'm ago';
    const hr = Math.floor(min / 60); if (hr < 24) return hr + 'h ago';
    const days = Math.floor(hr / 24); return days + 'd ago';
  }

  private recalculateUpcomingFromCache(): void {
    if (!this.cachedBookings.length) return; // nothing cached yet
    this.deriveUpcomingFromCache();
    this.cdr.markForCheck();
  }

  private parseDateTime(raw: any): number {
    if (!raw) return 0;
    if (typeof raw === 'number') return raw; // already epoch ms
    if (raw instanceof Date) return raw.getTime();
    let s = String(raw).trim();
    if (!s) return 0;
    // Normalize common backend formats (e.g. '2025-10-10 14:30', '2025-10-10T14:30', with / without Z)
    // Replace space between date & time with 'T'
    if (/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}/.test(s)) {
      s = s.replace(' ', 'T');
    }
    // If still missing seconds add :00
    if (/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}$/.test(s)) {
      s = s + ':00';
    }
    // If no timezone portion, assume local time; Date.parse will treat as local in most browsers for 'YYYY-MM-DDTHH:mm:ss'
    let t = Date.parse(s);
    if (isNaN(t) && !s.endsWith('Z')) {
      // Try appending Z (treat as UTC)
      t = Date.parse(s + 'Z');
    }
    return isNaN(t) ? 0 : t;
  }

  private deriveUpcomingFromCache(): void {
    const now = Date.now();
    const confirmed = this.cachedBookings.filter(b => b.bookingStatus === 'CONFIRMED');
    const upcomingConfirmed = confirmed.filter(b => {
      const depRaw = b.flightDetails?.departureTime || b.flightDetails?.originalDepartureTime;
      if (!depRaw) return false;
      const dep = this.parseDateTime(depRaw);
      return dep > now;
    });
    const fullUpcomingCount = upcomingConfirmed.length;
    this.upcomingFlights = upcomingConfirmed
      .sort((a: any, b: any) => this.parseDateTime(a.flightDetails?.departureTime || a.flightDetails?.originalDepartureTime) - this.parseDateTime(b.flightDetails?.departureTime || b.flightDetails?.originalDepartureTime))
      .map((booking: any) => {
        const parts = this.splitRoute(booking.flightDetails?.route || '');
        return {
          ...(booking.flightDetails || {}),
          originCity: parts.origin,
          destinationCity: parts.destination
        };
      })
      .slice(0, 3);
    if (this.statistics) {
      this.statistics.upcomingFlights = fullUpcomingCount; // still maintained internally (hidden in UI)
    }
  }

  // helper to count upcoming directly
  private countUpcoming(confirmed: any[]): number {
    const now = Date.now();
    return confirmed.filter(b => {
      const depRaw = b.flightDetails?.departureTime || b.flightDetails?.originalDepartureTime;
      if (!depRaw) return false;
      return this.parseDateTime(depRaw) > now;
    }).length;
  }
}
