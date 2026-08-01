import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, ActivatedRoute } from '@angular/router';
import { BookingService } from '../../../core/services/booking.service';
import { NotificationService } from '../../../core/services/notification.service';
import { Booking, BookingStatus } from '../../../core/models/booking.model';

@Component({
  selector: 'app-booking-history',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="booking-history">
      <div class="container">
        <!-- Header -->
        <div class="page-header">
          <h1>My Bookings</h1>
          <p>Manage your flight reservations and view booking history</p>
        </div>

        <!-- Filter Controls (moved above metrics) -->
        <div class="filter-controls">
          <div class="filter-tabs" role="tablist" aria-label="Booking status filters">
            <button
              *ngFor="let filter of statusFilters"
              type="button"
              class="filter-tab"
              role="tab"
              [attr.data-value]="filter.value === null ? 'ALL' : filter.value"
              [class.active]="selectedStatus === filter.value"
              [attr.aria-selected]="selectedStatus === filter.value"
              [attr.aria-pressed]="selectedStatus === filter.value"
              (click)="filterByStatus(filter.value)">
              <span class="tab-icon-wrapper">
                <i *ngIf="filter.value === null" class="fas fa-layer-group tab-icon"></i>
                <i *ngIf="filter.value === 'CONFIRMED'" class="fas fa-check-circle tab-icon confirmed"></i>
                <i *ngIf="filter.value === 'CANCELLED'" class="fas fa-times-circle tab-icon cancelled"></i>
              </span>
              <span class="tab-label">{{ filter.label }}</span>
              <span class="badge" *ngIf="filter.count > 0">{{ filter.count }}</span>
            </button>
          </div>
          <div class="view-controls">
            <button (click)="refreshBookings()" class="refresh-btn btn-sm" type="button" aria-label="Refresh bookings list">
              <i class="fas fa-sync-alt me-1"></i>Refresh
            </button>
          </div>
        </div>

        <!-- Metrics Bar (now below filters) -->
        <div class="metrics-bar" *ngIf="statistics">
          <div class="metric-card total">
            <span class="metric-label">Total Bookings</span>
            <span class="metric-value">{{ statistics.totalBookings }}</span>
          </div>
          <div class="metric-card confirmed">
            <span class="metric-label">Confirmed</span>
            <span class="metric-value">{{ statistics.confirmedBookings }}</span>
            <span *ngIf="statistics.totalBookings" class="metric-sub">{{ (statistics.confirmedBookings / statistics.totalBookings) | percent:'1.0-0' }}</span>
          </div>
          <div class="metric-card highlight spent">
            <span class="metric-label">Total Spent</span>
            <span class="metric-value">{{ formatPrice(statistics.totalAmountSpent) }}</span>
          </div>
        </div>

        <!-- Bookings List -->
        <div class="bookings-section">
          <div class="bookings-list" *ngIf="bookings.length > 0">
            <div
              *ngFor="let booking of bookings; trackBy: trackByBookingId"
              class="booking-card"
              [attr.data-booking-id]="booking.bookingId"
              [class.cancelled]="booking.bookingStatus === 'CANCELLED'"
              [class.expanded]="isExpanded(booking.bookingId)">

              <div class="booking-header" (click)="toggleDetails(booking)" role="button">
                <div class="booking-ref">
                  <h5>{{ booking.bookingReference }}</h5>
                  <span class="booking-date">{{ formatBookingDate(booking.bookingDate) }}</span>
                </div>
                <div class="booking-status meta-badges">
                  <span class="status-badge" [ngClass]="'status-' + booking.bookingStatus.toLowerCase()">
                    {{ getStatusLabel(booking.bookingStatus) }}
                  </span>
                  <span *ngIf="isDelayed(booking) && booking.flightDetails" class="delay-chip" title="Flight delayed">
                    <i class="fas fa-clock me-1"></i>+{{ formatDelay(booking.flightDetails.delayMinutes) }}
                  </span>
                  <span *ngIf="booking.paymentReference || detailsCache[booking.bookingId]?.booking?.paymentReference || detailsCache[booking.bookingId]?.booking?.paymentDetails?.reference" class="payment-ref-badge" title="Payment Reference">
                    {{ abbreviate(booking.paymentReference || detailsCache[booking.bookingId]?.booking?.paymentReference || detailsCache[booking.bookingId]?.booking?.paymentDetails?.reference) }}
                  </span>
                  <span class="chevron" [class.rotated]="isExpanded(booking.bookingId)"><i class="fas fa-chevron-down"></i></span>
                </div>
              </div>

              <div class="booking-summary-row">
                <div class="summary-col flight" *ngIf="booking.flightDetails">
                  <div class="flight-num">{{ booking.flightDetails.flightNumber }}</div>
                  <div class="route">{{ getRouteDisplay(booking.flightDetails) }}</div>
                  <div class="delay-indicator" *ngIf="isDelayed(booking) && booking.flightDetails">
                    <i class="fas fa-clock text-warning me-1"></i>Delayed +{{ formatDelay(booking.flightDetails.delayMinutes) }}
                  </div>
                </div>
                <div class="summary-col travel">
                  <div class="label">Travel</div>
                  <div class="value">{{ booking.seatsBooked }} seat(s) • {{ booking.travelClass }}</div>
                </div>
                <div class="summary-col amount">
                  <div class="label">Amount</div>
                  <div class="value">{{ formatPrice(booking.totalAmount) }}</div>
                </div>
              </div>

              <div class="details-panel" *ngIf="isExpanded(booking.bookingId)">
                <div class="details-grid" *ngIf="!loadingDetails.has(booking.bookingId); else loadingDetailTpl">
                  <div class="detail-item">
                    <span class="d-label">Booking Reference</span>
                    <span class="d-value mono">{{ booking.bookingReference }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="d-label">Payment Reference</span>
                    <span class="d-value mono">{{ booking.paymentReference || detailsCache[booking.bookingId]?.booking?.paymentReference || detailsCache[booking.bookingId]?.booking?.paymentDetails?.reference || '—' }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="d-label">Payment Method</span>
                    <span class="d-value">{{ booking.paymentMethod || detailsCache[booking.bookingId]?.booking?.paymentMethod || detailsCache[booking.bookingId]?.booking?.paymentDetails?.method || '—' }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="d-label">Payment Status</span>
                    <span class="d-value">{{ booking.paymentStatus }}</span>
                  </div>
                  <div class="detail-item" *ngIf="booking.flightDetails">
                    <span class="d-label">Departure</span>
                    <span class="d-value">
                      <ng-container *ngIf="isDelayed(booking); else normalDep">
                        <span class="original-time" *ngIf="booking.flightDetails.originalDepartureTime">{{ formatDate(booking.flightDetails.originalDepartureTime) }} {{ formatTime(booking.flightDetails.originalDepartureTime) }}</span>
                        <span class="arrow" *ngIf="booking.flightDetails.originalDepartureTime">→</span>
                        <span class="new-time">{{ formatDate(booking.flightDetails.departureTime) }} {{ formatTime(booking.flightDetails.departureTime) }}</span>
                        <span class="delay-badge ms-1">+{{ formatDelay(booking.flightDetails.delayMinutes) }}</span>
                      </ng-container>
                      <ng-template #normalDep>{{ formatDate(booking.flightDetails.departureTime) }} {{ formatTime(booking.flightDetails.departureTime) }}</ng-template>
                    </span>
                  </div>
                  <div class="detail-item" *ngIf="booking.flightDetails">
                    <span class="d-label">Arrival</span>
                    <span class="d-value">{{ formatDate(booking.flightDetails.arrivalTime) }} {{ formatTime(booking.flightDetails.arrivalTime) }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="d-label">Passenger</span>
                    <span class="d-value">{{ booking.passengerName }}<ng-container *ngIf="booking.passengerCount && booking.passengerCount>1"> + {{ booking.passengerCount-1 }} more</ng-container></span>
                  </div>
                  <div class="detail-item">
                    <span class="d-label">Class</span>
                    <span class="d-value">{{ booking.travelClass }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="d-label">Seats</span>
                    <span class="d-value">{{ booking.seatsBooked }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="d-label">Total Amount</span>
                    <span class="d-value">{{ formatPrice(booking.totalAmount) }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="d-label">Booked At</span>
                    <span class="d-value">{{ formatBookingDate(booking.bookingDate) }} {{ formatTime(booking.bookingDate) }}</span>
                  </div>
                </div>
                <ng-template #loadingDetailTpl>
                  <div class="details-loading"><span class="spinner-border spinner-border-sm"></span> Loading details...</div>
                </ng-template>
                <div class="panel-actions">
                  <button *ngIf="booking.canCancel" (click)="cancelBooking(booking)" class="btn btn-outline-danger btn-sm" [disabled]="cancelling.has(booking.bookingId)">
                    <span *ngIf="cancelling.has(booking.bookingId)" class="spinner-border spinner-border-sm me-1"></span>
                    <i *ngIf="!cancelling.has(booking.bookingId)" class="fas fa-times me-1"></i>
                    {{ cancelling.has(booking.bookingId) ? 'Cancelling...' : 'Cancel' }}
                  </button>
                  <button *ngIf="booking.bookingStatus === 'CONFIRMED'" (click)="downloadTicket(booking)" class="btn btn-outline-success btn-sm" [disabled]="downloading.has(booking.bookingId)">
                    <span *ngIf="downloading.has(booking.bookingId)" class="spinner-border spinner-border-sm me-1"></span>
                    <i *ngIf="!downloading.has(booking.bookingId)" class="fas fa-download me-1"></i>
                    {{ downloading.has(booking.bookingId) ? 'Downloading...' : 'E-Ticket' }}
                  </button>
                </div>
              </div>
            </div>
          </div>

          <!-- Empty State -->
          <div *ngIf="bookings.length === 0 && !loading" class="empty-state">
            <div class="empty-content">
              <i class="fas fa-ticket-alt"></i>
              <h3>No Bookings Found</h3>
              <p>You haven't made any bookings yet. Start exploring flights!</p>
              <a routerLink="/passenger/search" class="btn btn-primary">
                <i class="fas fa-search me-2"></i>Search Flights
              </a>
            </div>
          </div>

          <!-- Pagination -->
          <div class="pagination-section" *ngIf="totalPages > 1">
            <nav>
              <ul class="pagination">
                <li class="page-item" [class.disabled]="currentPage === 0">
                  <button class="page-link" (click)="goToPage(currentPage - 1)">
                    <i class="fas fa-chevron-left"></i>
                  </button>
                </li>
                <li
                  *ngFor="let page of getPageNumbers()"
                  class="page-item"
                  [class.active]="page === currentPage">
                  <button class="page-link" (click)="goToPage(page)">{{ page + 1 }}</button>
                </li>
                <li class="page-item" [class.disabled]="currentPage === totalPages - 1">
                  <button class="page-link" (click)="goToPage(currentPage + 1)">
                    <i class="fas fa-chevron-right"></i>
                  </button>
                </li>
              </ul>
            </nav>
          </div>
        </div>
      </div>
    </div>
  `,
  styleUrl: './booking-history.component.scss'
})
export class BookingHistoryComponent implements OnInit {
  bookings: Booking[] = [];
  statistics: any = null;
  loading = false;

  currentPage = 0;
  totalPages = 0;
  totalElements = 0;
  pageSize = 10;

  selectedStatus: string | null = null;
  statusFilters = [
    { value: null, label: 'All Bookings', count: 0 },
    { value: 'CONFIRMED', label: 'Confirmed', count: 0 },
    { value: 'CANCELLED', label: 'Cancelled', count: 0 }
  ];

  detailsCache: { [id: number]: any } = {};
  expanded: Set<number> = new Set<number>();
  loadingDetails: Set<number> = new Set<number>();
  cancelling: Set<number> = new Set<number>();
  downloading: Set<number> = new Set<number>(); // NEW: track e-ticket downloads

  private deepLinkBookingId?: number; // Added: booking id from route param

  constructor(
    private readonly bookingService: BookingService,
    private readonly notificationService: NotificationService,
    private readonly route: ActivatedRoute // Added
  ) {}

  ngOnInit(): void {
    // Capture booking id from route params (supports /passenger/bookings/:id)
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      const parsed = Number.parseInt(idParam, 10);
      if (!Number.isNaN(parsed)) this.deepLinkBookingId = parsed;
    }

    // Also react to future param changes (e.g., navigating between bookings while staying on component)
    this.route.paramMap.subscribe(pm => {
      const p = pm.get('id');
      if (p) {
        const v = Number.parseInt(p, 10);
        if (!Number.isNaN(v)) {
          this.deepLinkBookingId = v;
          // If bookings already loaded attempt immediate expand
          this.tryExpandDeepLinked();
        }
      }
    });

    this.loadBookingHistory();
    this.loadStatistics();
  }

  loadBookingHistory(): void {
    this.loading = true;
    this.bookingService.getPassengerBookingHistory(
      this.currentPage,
      this.pageSize,
      'bookingDate',
      'desc',
      this.selectedStatus as BookingStatus
    ).subscribe({
      next: (response) => {
        this.loading = false;
        if (response.success && response.data) {
          this.bookings = response.data.content || [];
          this.totalPages = response.data.totalPages || 0;
          this.totalElements = response.data.totalElements || 0;
          this.currentPage = response.data.currentPage || 0;
          // Attempt to expand deep-linked booking after list populated
          this.tryExpandDeepLinked();
        } else {
          this.bookings = [];
        }
      },
      error: () => {
        this.loading = false;
        this.bookings = [];
        this.notificationService.showError('Error loading booking history');
      }
    });
  }

  private tryExpandDeepLinked() {
    if (!this.deepLinkBookingId) return;
    const target = this.bookings.find(b => b.bookingId === this.deepLinkBookingId);
    if (target) {
      if (!this.expanded.has(target.bookingId)) {
        this.expanded.add(target.bookingId);
      }
      if (!this.detailsCache[target.bookingId]) {
        const id = target.bookingId;
        this.loadingDetails.add(id);
        this.bookingService.getPassengerBookingDetails(id).subscribe({
          next: resp => {
            this.loadingDetails.delete(id);
            if (resp?.success && resp.booking) {
              this.detailsCache[id] = resp;
            } else if (resp?.booking) {
              this.detailsCache[id] = resp; // tolerate shape without success
            } else {
              this.detailsCache[id] = { booking: {} };
            }
            this.scrollBookingIntoView(id);
          },
          error: () => {
            this.loadingDetails.delete(id);
            this.notificationService.showWarning('Unable to load booking details');
            this.detailsCache[id] = { booking: {} };
            this.scrollBookingIntoView(id);
          }
        });
      } else {
        // Details already cached, scroll immediately
        this.scrollBookingIntoView(target.bookingId);
      }
      this.deepLinkBookingId = undefined;
    }
  }

  private scrollBookingIntoView(id: number) {
    // Delay slightly to ensure DOM updated
    setTimeout(() => {
      try {
        const el = document.querySelector(`[data-booking-id='${id}']`);
        if (el) {
          (el as HTMLElement).scrollIntoView({ behavior: 'smooth', block: 'start' });
        }
      } catch {/* no-op */}
    }, 50);
  }

  loadStatistics(): void {
    this.bookingService.getBookingStatistics().subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.statistics = response.data;
          this.updateFilterCounts();
        }
      },
      error: (error) => {
        console.error('Error loading statistics:', error);
      }
    });
  }

  updateFilterCounts(): void {
    if (this.statistics) {
      this.statusFilters[0].count = this.statistics.totalBookings;
      this.statusFilters[1].count = this.statistics.confirmedBookings;
      this.statusFilters[2].count = this.statistics.cancelledBookings;
    }
  }

  filterByStatus(status: string | null): void {
    this.selectedStatus = status;
    this.currentPage = 0;
    this.loadBookingHistory();
  }

  refreshBookings(): void {
    this.loadBookingHistory();
  }

  cancelBooking(booking: Booking): void {
    if (!booking) return;
    if (confirm(`Are you sure you want to cancel booking ${booking.bookingReference}?`)) {
      const id = booking.bookingId;
      this.cancelling.add(id);
      this.bookingService.cancelPassengerBooking(id).subscribe({
        next: (resp) => {
          this.notificationService.showSuccess('Booking cancelled successfully');
          this.cancelling.delete(id);
          // Refresh list & statistics to reflect freed seats
            this.loadBookingHistory();
            this.loadStatistics();
            this.expanded.delete(id);
        },
        error: (error) => {
          this.cancelling.delete(id);
          const msg = error?.error?.message || 'Failed to cancel booking';
          this.notificationService.showError(msg);
        }
      });
    }
  }

  downloadTicket(booking: Booking): void {
    if (!booking) return;
    if (booking.bookingStatus !== 'CONFIRMED') {
      this.notificationService.showWarning('E-ticket available only for confirmed bookings');
      return;
    }
    const id = booking.bookingId;
    // Avoid duplicate clicks
    if (this.downloading.has(id)) return;
    this.downloading.add(id);
    this.bookingService.downloadPassengerTicket(id).subscribe({
      next: (blob: Blob) => {
        this.downloading.delete(id);
        const isPdf = blob && blob.type === 'application/pdf';
        if (!isPdf) {
          blob.text().then(t => {
            try {
              const json = JSON.parse(t);
              this.notificationService.showError(json.message || 'Ticket not available');
            } catch {
              this.notificationService.showWarning('Unexpected ticket response');
            }
          });
          return;
        }
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `E-Ticket-${booking.bookingReference}.pdf`;
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        window.URL.revokeObjectURL(url);
        this.notificationService.showSuccess('E-ticket downloaded');
      },
      error: (err) => {
        this.downloading.delete(id);
        const fallback = 'Failed to download ticket';
        if (err?.error instanceof Blob) {
          const blob: Blob = err.error;
          blob.text().then(t => {
            let msg = fallback;
            try {
              const json = JSON.parse(t);
              if (json?.message) msg = json.message;
              else if (json?.error) msg = json.error;
            } catch { }
            if (err.status === 403) msg = msg || 'Access denied for this booking';
            if (err.status === 404) msg = msg || 'Booking not found';
            if (err.status === 409) msg = msg || 'Booking not confirmed yet';
            this.notificationService.showError(msg);
          });
        } else {
          const msg = err?.error?.message || (err.status === 409 ? 'Booking not confirmed yet' : fallback);
          this.notificationService.showError(msg);
        }
      }
    });
  }

  toggleDetails(booking: Booking): void {
    const id = booking.bookingId;
    if (this.expanded.has(id)) {
      this.expanded.delete(id);
      return;
    }
    this.expanded.add(id);
    if (!this.detailsCache[id]) {
      this.loadingDetails.add(id);
      this.bookingService.getPassengerBookingDetails(id).subscribe({
        next: resp => {
          this.loadingDetails.delete(id);
          if (resp?.success && resp.booking) {
            this.detailsCache[id] = resp;
          } else if (resp?.booking) {
            this.detailsCache[id] = resp; // tolerate shape without success
          } else {
            this.detailsCache[id] = { booking: {} };
          }
        },
        error: () => {
          this.loadingDetails.delete(id);
          this.notificationService.showWarning('Unable to load booking details');
          this.detailsCache[id] = { booking: {} };
        }
      });
    }
  }

  isExpanded(id: number): boolean { return this.expanded.has(id); }

  abbreviate(ref: string): string {
    if (!ref) return '';
    return ref.length > 14 ? ref.slice(0, 6) + '…' + ref.slice(-4) : ref;
  }

  goToPage(page: number): void {
    if (page >= 0 && page < this.totalPages) {
      this.currentPage = page;
      this.loadBookingHistory();
    }
  }

  getPageNumbers(): number[] {
    const pages = [];
    const maxPages = Math.min(this.totalPages, 5);

    let startPage = Math.max(0, this.currentPage - 2);
    let endPage = Math.min(this.totalPages - 1, startPage + maxPages - 1);

    if (endPage - startPage < maxPages - 1) {
      startPage = Math.max(0, endPage - maxPages + 1);
    }

    for (let i = startPage; i <= endPage; i++) {
      pages.push(i);
    }

    return pages;
  }

  // Utility methods
  formatPrice(price: number): string {
    return this.bookingService.formatPrice(price);
  }

  formatBookingDate(date: string): string {
    return new Date(date).toLocaleDateString('en-IN', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
  }

  formatTime(dateTime: string): string {
    return new Date(dateTime).toLocaleTimeString('en-IN', {
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  formatDate(dateTime: string): string {
    return new Date(dateTime).toLocaleDateString('en-IN', {
      month: 'short',
      day: 'numeric'
    });
  }

  formatMemberSince(date: string): string {
    return new Date(date).toLocaleDateString('en-IN', {
      year: 'numeric',
      month: 'short'
    });
  }

  getStatusLabel(status: BookingStatus): string {
    switch (status) {
      case BookingStatus.CONFIRMED: return 'Confirmed';
      case BookingStatus.CANCELLED: return 'Cancelled';
      default: return status;
    }
  }

  trackByBookingId(index: number, booking: Booking): number {
    return booking.bookingId;
  }

  getRouteDisplay(flight: any): string {
    if (!flight) return '';
    if (flight.route && typeof flight.route === 'string') return flight.route;
    if (flight.route && flight.route.origin && flight.route.destination) {
      return `${flight.route.origin} → ${flight.route.destination}`;
    }
    if (flight.originCity && flight.destinationCity) {
      return `${flight.originCity} → ${flight.destinationCity}`;
    }
    if (flight.origin && flight.destination) {
      return `${flight.origin} → ${flight.destination}`;
    }
    return '';
  }

  isDelayed(booking: Booking): boolean {
    return !!booking?.flightDetails && !!booking.flightDetails.delayMinutes && booking.flightDetails.delayMinutes > 0;
  }

  formatDelay(minutes?: number | null): string {
    if (!minutes || minutes <= 0) return '0m';
    const h = Math.floor(minutes / 60);
    const m = minutes % 60;
    if (h > 0 && m > 0) return `${h}h ${m}m`;
    if (h > 0) return `${h}h`;
    return `${m}m`;
  }

  // === GST Helpers (UI estimation) ===
  // Removed GST estimation helpers to avoid showing incorrect breakdown; only total amount retained.
}
