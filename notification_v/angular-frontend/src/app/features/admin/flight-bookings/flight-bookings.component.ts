import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { BookingService } from '../../../core/services/booking.service';
import { NotificationService } from '../../../core/services/notification.service';
import { Booking } from '../../../core/models/booking.model';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-flight-bookings',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <div class="flight-bookings-container" *ngIf="!loading; else loadingTpl">
      <div class="header">
        <div>
          <h1>Flight Bookings</h1>
          <p *ngIf="flightId">All bookings for flight ID: <strong>{{ flightId }}</strong></p>
        </div>
        <div class="actions">
          <button class="btn btn-outline-secondary" (click)="goBack()">
            <i class="fas fa-arrow-left me-2"></i>Back
          </button>
          <button class="btn btn-outline-primary" (click)="refresh()">
            <i class="fas fa-sync me-2"></i>Refresh
          </button>
        </div>
      </div>

      <div class="stats" *ngIf="bookings.length > 0">
        <div class="stat-card">
          <div class="label">Total Bookings</div>
            <div class="value">{{ bookings.length }}</div>
        </div>
        <div class="stat-card">
          <div class="label">Confirmed</div>
          <div class="value confirmed">{{ confirmedCount }}</div>
        </div>
        <div class="stat-card">
          <div class="label">Cancelled</div>
          <div class="value cancelled">{{ cancelledCount }}</div>
        </div>
        <div class="stat-card">
          <div class="label">Seats Booked</div>
          <div class="value">{{ totalSeatsBooked }}</div>
        </div>
        <div class="stat-card">
          <div class="label">Revenue (₹)</div>
          <div class="value revenue">{{ totalRevenue | number:'1.2-2' }}</div>
        </div>
      </div>

      <div *ngIf="bookings.length === 0" class="empty-state">
        <i class="fas fa-ticket-alt"></i>
        <h3>No bookings found</h3>
        <p>There are currently no bookings for this flight.</p>
      </div>

      <div class="table-responsive" *ngIf="bookings.length > 0">
        <table class="table table-striped table-hover align-middle">
          <thead>
            <tr>
              <th>#</th>
              <th>Reference</th>
              <th>Passenger</th>
              <th>Class</th>
              <th>Seats</th>
              <th>Unit Price (₹)</th>
              <th>Total (₹)</th>
              <th>Status</th>
              <th>Payment</th>
              <th>Booked At</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let b of bookings; index as i; trackBy: trackByBookingId">
              <td>{{ i + 1 }}</td>
              <td><code>{{ b.bookingReference }}</code></td>
              <td>
                <div class="passenger-name">{{ b.passengerName }}<span *ngIf="(b.passengerCount || 0) > 1"> + {{ (b.passengerCount || 0) - 1 }} more</span></div>
                <div class="sub" *ngIf="b.passengerEmail">{{ b.passengerEmail }}</div>
                <div class="passenger-list" *ngIf="(b.passengerCount || 0) > 1">
                  <small class="text-muted">[
                    <ng-container *ngFor="let p of (b.passengers || []); let pi = index">
                      {{ p.name }}<span *ngIf="pi < ((b.passengers?.length || 0) - 1)">; </span>
                    </ng-container>
                  ]</small>
                </div>
              </td>
              <td>{{ b.travelClass || 'ECONOMY' }}</td>
              <td>{{ b.seatsBooked }}</td>
              <td>{{ b.unitPrice | number:'1.2-2' }}</td>
              <td><strong>{{ b.totalAmount | number:'1.2-2' }}</strong></td>
              <td>
                <span class="badge status-badge" [ngClass]="'status-' + (b.bookingStatus || '').toLowerCase()">{{ b.bookingStatus }}</span>
              </td>
              <td>
                <span class="badge payment-badge" [ngClass]="'pay-' + (b.paymentStatus || '').toLowerCase()">{{ b.paymentStatus }}</span>
              </td>
              <td>{{ formatDateTime(b.bookingDate) }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <ng-template #loadingTpl>
      <div class="loading">
        <div class="spinner-border"></div>
        <p>Loading flight bookings...</p>
      </div>
    </ng-template>
  `,
  styleUrls: ['./flight-bookings.component.scss']
})
export class FlightBookingsComponent implements OnInit, OnDestroy {
  flightId!: number;
  bookings: Booking[] = [];
  loading = true;
  sub?: Subscription;
  confirmedCount = 0;
  cancelledCount = 0;
  totalSeatsBooked = 0;
  totalRevenue = 0;

  constructor(
    private route: ActivatedRoute,
    private bookingService: BookingService,
    private notification: NotificationService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.sub = this.route.paramMap.subscribe(p => {
      const id = p.get('flightId');
      if (id) {
        this.flightId = +id;
        this.loadBookings();
      }
    });
  }

  loadBookings(): void {
    this.loading = true;
    this.bookingService.getAdminFlightBookings(this.flightId).subscribe({
      next: resp => {
        this.loading = false;
        if (resp.success) {
          this.bookings = resp.bookings;
          this.computeStats();
        } else {
          this.notification.showError(resp.message || 'Failed to load bookings');
        }
      },
      error: err => {
        this.loading = false;
        console.error('Error loading flight bookings', err);
        this.notification.showError('Error loading flight bookings');
      }
    });
  }

  computeStats(): void {
    this.confirmedCount = this.bookings.filter(b => b.bookingStatus === 'CONFIRMED').length;
    this.cancelledCount = this.bookings.filter(b => b.bookingStatus === 'CANCELLED').length;
    this.totalSeatsBooked = this.bookings.reduce((sum, b) => sum + (b.seatsBooked || 0), 0);
    this.totalRevenue = this.bookings
      .filter(b => b.bookingStatus === 'CONFIRMED')
      .reduce((sum, b) => sum + (b.totalAmount || 0), 0);
  }

  refresh(): void {
    this.loadBookings();
    this.notification.showSuccess('Bookings refreshed');
  }

  goBack(): void {
    this.router.navigate(['/admin/flights/manage']);
  }

  formatDateTime(dt?: string): string {
    if (!dt) return '—';
    const d = new Date(dt);
    return d.toLocaleString('en-IN', { hour12: false });
  }

  trackByBookingId(index: number, b: Booking): number { return b.bookingId; }

  ngOnDestroy(): void { this.sub?.unsubscribe(); }
}
