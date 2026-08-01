import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { PassengerNotificationService } from '../../../core/services/passenger-notification.service'; // Added
import { BookingService } from '../../../core/services/booking.service';
import { NotificationService } from '../../../core/services/notification.service';

@Component({
  selector: 'app-booking-confirmation',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="confirmation-container">
      <div class="container">
        <div class="row justify-content-center">
          <div class="col-md-8">
            <div class="confirmation-card">
              <div class="confirmation-header">
                <div class="success-icon">
                  <i class="fas fa-check-circle"></i>
                </div>
                <h2>Booking Confirmed!</h2>
                <p class="lead">Your flight has been successfully booked</p>
              </div>

              <div class="booking-details" *ngIf="confirmedBooking">
                <h5><i class="fas fa-ticket-alt me-2"></i>Booking Details</h5>
                <div class="details-grid">
                  <div class="detail-item">
                    <span class="label">Booking Reference</span>
                    <span class="value booking-ref">{{ confirmedBooking.bookingReference }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="label">Payment Reference</span>
                    <span class="value">{{ confirmedBooking.paymentReference }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="label">Passenger Name</span>
                    <span class="value">{{ confirmedBooking.passengerName }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="label">Email</span>
                    <span class="value">{{ confirmedBooking.passengerEmail }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="label">Phone</span>
                    <span class="value">{{ confirmedBooking.passengerPhone }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="label">Flight ID</span>
                    <span class="value">{{ confirmedBooking.flightId }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="label">Travel Class</span>
                    <span class="value">{{ confirmedBooking.travelClass }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="label">Seats Booked</span>
                    <span class="value">{{ confirmedBooking.seatsBooked || confirmedBooking.seatsRequested }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="label">Payment Method</span>
                    <span class="value">{{ getPaymentMethodLabel(confirmedBooking.paymentMethod) }}</span>
                  </div>
                  <div class="detail-item total">
                    <span class="label">Total Amount Paid</span>
                    <span class="value amount">{{ formatPrice(confirmedBooking.totalAmount) }}</span>
                  </div>
                  <div class="detail-item" *ngIf="confirmedBooking.passengerCount > 1">
                    <span class="label">Passengers</span>
                    <span class="value">{{ confirmedBooking.passengerCount }}</span>
                  </div>
                  <div class="detail-item" *ngIf="confirmedBooking.passengerCount > 1">
                    <span class="label">Passenger List</span>
                    <span class="value">
                      <ng-container *ngFor="let p of confirmedBooking.passengers; let i = index;">
                        <span>{{ i+1 }}. {{ p.name }}</span><span *ngIf="i < confirmedBooking.passengers.length-1">; </span>
                      </ng-container>
                    </span>
                  </div>
                </div>
              </div>

              <div class="confirmation-actions">
                <button (click)="downloadTicket()" class="btn btn-primary" [disabled]="downloading">
                  <i class="fas fa-download me-2"></i>Download E-Ticket
                </button>
                <button (click)="viewBookings()" class="btn btn-outline-primary">
                  <i class="fas fa-list me-2"></i>View My Bookings
                </button>
                <button (click)="bookAnother()" class="btn btn-outline-secondary">
                  <i class="fas fa-plus me-2"></i>Book Another Flight
                </button>
              </div>

              <div class="important-info">
                <h6><i class="fas fa-info-circle me-2"></i>Important Information</h6>
                <ul>
                  <li>Please arrive at the airport at least 2 hours before domestic flights and 3 hours before international flights</li>
                  <li>Carry a valid government-issued photo ID for check-in</li>
                  <li>You can cancel your booking up to 24 hours before departure</li>
                  <li>E-ticket and booking confirmation have been sent to your email</li>
                </ul>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .confirmation-container {
      padding: 2rem 0;
      min-height: 80vh;
      background: linear-gradient(135deg, #28a745 0%, #20c997 100%);
    }

    .confirmation-card {
      background: white;
      border-radius: 12px;
      box-shadow: 0 10px 30px rgba(0,0,0,0.1);
      overflow: hidden;
    }

    .confirmation-header {
      background: #f8f9fa;
      padding: 3rem 2rem;
      text-align: center;
      border-bottom: 1px solid #e9ecef;
    }

    .success-icon {
      font-size: 4rem;
      color: #28a745;
      margin-bottom: 1rem;
    }

    .confirmation-header h2 {
      color: #28a745;
      margin-bottom: 0.5rem;
    }

    .booking-details {
      padding: 2rem;
    }

    .booking-details h5 {
      color: #495057;
      margin-bottom: 1.5rem;
      padding-bottom: 0.5rem;
      border-bottom: 2px solid #e9ecef;
    }

    .details-grid {
      display: grid;
      gap: 1rem;
    }

    .detail-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 0.75rem;
      background: #f8f9fa;
      border-radius: 6px;
      border-left: 4px solid #007bff;
    }

    .detail-item.total {
      background: #e8f5e8;
      border-left-color: #28a745;
      font-weight: bold;
      font-size: 1.1rem;
    }

    .label {
      font-weight: 500;
      color: #6c757d;
    }

    .value {
      font-weight: 600;
      color: #495057;
    }

    .booking-ref {
      font-family: 'Courier New', monospace;
      background: #007bff;
      color: white;
      padding: 0.25rem 0.5rem;
      border-radius: 4px;
      font-size: 0.9rem;
    }

    .amount {
      color: #28a745;
      font-size: 1.2rem;
    }

    .confirmation-actions {
      padding: 2rem;
      display: flex;
      gap: 1rem;
      justify-content: center;
      flex-wrap: wrap;
      border-top: 1px solid #e9ecef;
      background: #f8f9fa;
    }

    .important-info {
      padding: 2rem;
      background: #fff3cd;
      border-top: 1px solid #ffeaa7;
    }

    .important-info h6 {
      color: #856404;
      margin-bottom: 1rem;
    }

    .important-info ul {
      margin: 0;
      padding-left: 1.5rem;
      color: #856404;
    }

    .important-info li {
      margin-bottom: 0.5rem;
    }

    @media (max-width: 768px) {
      .confirmation-actions {
        flex-direction: column;
      }

      .confirmation-header {
        padding: 2rem 1rem;
      }

      .booking-details,
      .important-info {
        padding: 1.5rem;
      }
    }
  `]
})
export class BookingConfirmationComponent implements OnInit {
  confirmedBooking: any = null;
  downloading = false;
  private downloadAttempts = 0; // NEW: track retry attempts
  private maxDownloadAttempts = 5; // NEW: max retries
  private retryScheduleMs = [0, 2000, 4000, 6000, 10000]; // NEW: progressive backoff

  constructor(private router: Router, private passengerNotificationService: PassengerNotificationService, private bookingService: BookingService, private notification: NotificationService) {}

  ngOnInit(): void {
    // Get confirmed booking data from navigation state
    const navigation = this.router.getCurrentNavigation();
    if (navigation?.extras.state) {
      this.confirmedBooking = navigation.extras.state['confirmedBooking'];
    }

    // If no booking data, redirect to dashboard
    if (!this.confirmedBooking) {
      this.router.navigate(['/passenger/dashboard']);
      return;
    }

    // Trigger immediate notification refresh (in case notification created just now)
    this.passengerNotificationService.triggerRefresh();
    // And schedule a second refresh shortly later to catch any delayed backend emission
    setTimeout(() => this.passengerNotificationService.triggerRefresh(), 3000);
  }

  downloadTicket(): void {
    if (!this.confirmedBooking) return;
    if (this.downloading) return;
    if ((this.confirmedBooking.bookingStatus || '').toUpperCase() !== 'CONFIRMED') {
      // Occasionally local object might still say CONFIRMED but backend not yet; proceed anyway.
      this.notification.showInfo('Ticket generation in progress. We\'ll fetch it shortly...');
    }
    const bookingId = this.confirmedBooking.bookingId || this.confirmedBooking.id;
    if (!bookingId) {
      this.notification.showError('Booking ID missing – cannot download ticket');
      return;
    }
    this.downloadAttempts = 0;
    this.downloading = true;
    this.tryDownloadTicket(bookingId);
  }

  // NEW: central retry-aware downloader
  private tryDownloadTicket(bookingId: number) {
    const attempt = this.downloadAttempts + 1;
    this.bookingService.downloadPassengerTicket(bookingId).subscribe({
      next: (blob: Blob) => {
        // Validate PDF
        const isPdf = blob && (blob.type === 'application/pdf' || blob.type === 'application/octet-stream' || /pdf/i.test((blob as any).type));
        if (!isPdf) {
          // Maybe backend responded with JSON (error) using 200 status
          blob.text().then(text => {
            try {
              const json = JSON.parse(text);
              const msg = json.message || 'Ticket not available yet';
              this.handleDownloadFailure(msg, bookingId);
            } catch {
              this.handleDownloadFailure('Unexpected ticket response', bookingId);
            }
          });
          return;
        }
        // Success path
        this.finishPdfDownload(blob, bookingId);
      },
      error: err => {
        // Inspect HTTP status
        if (err?.status === 409) {
          // Booking confirmed locally but backend not finished generating ticket; retry if attempts left
            const remaining = this.maxDownloadAttempts - (this.downloadAttempts + 1);
            if (this.downloadAttempts < this.maxDownloadAttempts - 1) {
              const delay = this.retryScheduleMs[Math.min(this.downloadAttempts + 1, this.retryScheduleMs.length - 1)];
              this.downloadAttempts++;
              if (attempt === 1) {
                this.notification.showInfo('Ticket is being prepared. Retrying shortly...');
              }
              setTimeout(() => this.tryDownloadTicket(bookingId), delay);
              return;
            }
            this.handleDownloadFailure('Ticket not ready yet. Please try again from bookings page.', bookingId, true);
            return;
        }
        if (err?.error instanceof Blob) {
          // Attempt to parse error blob
          (err.error as Blob).text().then(text => {
            let msg = 'Failed to download ticket';
            try { const json = JSON.parse(text); msg = json.message || json.error || msg; } catch {}
            this.handleDownloadFailure(msg, bookingId, err.status === 404 || err.status === 403);
          });
        } else {
          const msg = err?.error?.message || 'Failed to download ticket';
          this.handleDownloadFailure(msg, bookingId, err?.status === 404 || err?.status === 403);
        }
      }
    });
  }

  // NEW: finalize successful PDF download
  private finishPdfDownload(blob: Blob, bookingId: number) {
    this.downloading = false;
    this.downloadAttempts = 0;
    const ref = this.confirmedBooking?.bookingReference || 'ticket';
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `E-Ticket-${ref}.pdf`;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    window.URL.revokeObjectURL(url);
    this.notification.showSuccess('E-ticket downloaded');
  }

  // NEW: common failure/finish path with fallback logic
  private handleDownloadFailure(message: string, bookingId: number, stopRetries: boolean = false) {
    if (!stopRetries && this.downloadAttempts < this.maxDownloadAttempts - 1) {
      // Will retry (already scheduled by caller if appropriate) – do not clear downloading yet
      // Provide minimal feedback only on first significant parse failure
      if (this.downloadAttempts === 0) {
        this.notification.showInfo(message + ' (retrying)');
      }
      return;
    }
    // Exhausted or non-retriable
    this.downloading = false;
    this.notification.showWarning(message);
    // As a user convenience, offer text fallback if booking is confirmed
    if ((this.confirmedBooking?.bookingStatus || '').toUpperCase() === 'CONFIRMED') {
      this.generateTextTicketFallback();
      this.notification.showInfo('Provided text ticket fallback');
    }
  }

  private generateTextTicketFallback(): void {
    const passengerLines = (this.confirmedBooking.passengers && this.confirmedBooking.passengers.length>1)
      ? '\nADDITIONAL PASSENGERS\n---------------------\n' + this.confirmedBooking.passengers.map((p:any,i:number)=> `${i+1}. ${p.name}${p.email? ' ('+p.email+')':''}`).join('\n') + '\n'
      : '';
    const ticketContent = `E-TICKET CONFIRMATION\n=====================\n\nBooking Reference: ${this.confirmedBooking.bookingReference}\nPayment Reference: ${this.confirmedBooking.paymentReference}\n\nPRIMARY PASSENGER\n-----------------\nName: ${this.confirmedBooking.passengerName}\nEmail: ${this.confirmedBooking.passengerEmail}\nPhone: ${this.confirmedBooking.passengerPhone || '-'}\n${passengerLines}FLIGHT DETAILS\n--------------\nFlight ID: ${this.confirmedBooking.flightId}\nTravel Class: ${this.confirmedBooking.travelClass}\nSeats: ${this.confirmedBooking.seatsBooked || this.confirmedBooking.seatsRequested}\n\nPAYMENT DETAILS\n---------------\nAmount Paid: ${this.formatPrice(this.confirmedBooking.totalAmount)}\nPayment Method: ${this.getPaymentMethodLabel(this.confirmedBooking.paymentMethod)}\nBooking Date: ${new Date(this.confirmedBooking.bookingDate).toLocaleString()}\n\nPlease carry this e-ticket (PDF/Text) and a valid ID for check-in.\n`;
    const blob = new Blob([ticketContent], { type: 'text/plain' });
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `e-ticket-${this.confirmedBooking.bookingReference}.txt`;
    link.click();
    window.URL.revokeObjectURL(url);
  }

  viewBookings(): void {
    this.router.navigate(['/passenger/bookings']);
  }

  bookAnother(): void {
    this.router.navigate(['/passenger/search']);
  }

  formatPrice(price: number): string {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      minimumFractionDigits: 0
    }).format(price || 0);
  }

  getPaymentMethodLabel(method: string): string {
    const methodLabels: { [key: string]: string } = {
      'CREDIT_CARD': 'Credit Card',
      'DEBIT_CARD': 'Debit Card',
      'NET_BANKING': 'Net Banking',
      'UPI': 'UPI',
      'DIGITAL_WALLET': 'Digital Wallet'
    };
    return methodLabels[method] || method;
  }
}
