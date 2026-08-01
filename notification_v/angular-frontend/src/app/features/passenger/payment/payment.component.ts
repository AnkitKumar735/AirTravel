import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { BookingService } from '../../../core/services/booking.service';
import { NotificationService } from '../../../core/services/notification.service';
import { PaymentMethod, PaymentRequest } from '../../../core/models/booking.model';
import { PassengerNotificationService } from '../../../core/services/passenger-notification.service'; // Added

@Component({
  selector: 'app-payment',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="payment-container">
      <div class="container">
        <div class="row justify-content-center">
          <div class="col-md-8">
            <div class="payment-card">
              <div class="payment-header">
                <h3><i class="fas fa-credit-card me-2"></i>Payment Information</h3>
                <p class="text-muted">Complete your booking by choosing a payment method</p>
              </div>

              <div class="booking-summary" *ngIf="bookingData">
                <h5>Booking Summary</h5>
                <div class="summary-details">
                  <div class="detail-row">
                    <span>Flight:</span>
                    <span>{{ bookingData.flightNumber || 'N/A' }}</span>
                  </div>
                  <div class="detail-row">
                    <span>Passenger:</span>
                    <span>{{ bookingData.passengerName }}</span>
                  </div>
                  <div class="detail-row">
                    <span>Seats:</span>
                    <span>{{ bookingData.seatsBooked || bookingData.seatsRequested }}</span>
                  </div>
                  <div class="detail-row total">
                    <span>Total Amount:</span>
                    <span class="amount">{{ formatPrice(bookingData.totalAmount) }}</span>
                  </div>
                </div>
              </div>

              <form [formGroup]="paymentForm" (ngSubmit)="processPayment()" class="payment-form">
                <div class="form-group">
                  <label>Select Payment Method</label>
                  <div class="payment-methods">
                    <div *ngFor="let method of paymentMethods"
                         class="payment-method-option"
                         [class.selected]="selectedPaymentMethod === method.value"
                         (click)="selectPaymentMethod(method.value)">
                      <i [class]="method.icon + ' payment-icon'"></i>
                      <span class="method-label">{{ method.label }}</span>
                      <i class="fas fa-check-circle selected-icon" *ngIf="selectedPaymentMethod === method.value"></i>
                    </div>
                  </div>
                </div>

                <div class="payment-details" *ngIf="selectedPaymentMethod">
                  <div class="form-group">
                    <label for="paymentReference">Payment Reference</label>
                    <input
                      type="text"
                      id="paymentReference"
                      class="form-control"
                      [value]="paymentReference"
                      readonly>
                    <small class="form-text text-muted">This reference will be used for your transaction</small>
                  </div>
                </div>

                <div class="payment-actions">
                  <button type="button" (click)="goBack()" class="btn btn-outline-secondary">
                    <i class="fas fa-arrow-left me-2"></i>Back
                  </button>
                  <button type="submit"
                          [disabled]="!paymentForm.valid || processing"
                          class="btn btn-success btn-lg">
                    <span *ngIf="processing" class="spinner-border spinner-border-sm me-2"></span>
                    <i *ngIf="!processing" class="fas fa-lock me-2"></i>
                    {{ processing ? 'Processing...' : 'Pay ' + formatPrice(bookingData?.totalAmount || 0) }}
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .payment-container {
      padding: 2rem 0;
      min-height: 80vh;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    }

    .payment-card {
      background: white;
      border-radius: 12px;
      box-shadow: 0 10px 30px rgba(0,0,0,0.1);
      overflow: hidden;
    }

    .payment-header {
      background: #f8f9fa;
      padding: 2rem;
      border-bottom: 1px solid #e9ecef;
      text-align: center;
    }

    .booking-summary {
      padding: 1.5rem;
      background: #f8f9fa;
      margin: 1.5rem;
      border-radius: 8px;
    }

    .summary-details .detail-row {
      display: flex;
      justify-content: space-between;
      padding: 0.5rem 0;
      border-bottom: 1px solid #e9ecef;
    }

    .summary-details .detail-row.total {
      font-weight: bold;
      font-size: 1.1rem;
      border-bottom: none;
      margin-top: 0.5rem;
      padding-top: 1rem;
      border-top: 2px solid #007bff;
    }

    .amount {
      color: #28a745;
      font-weight: bold;
    }

    .payment-form {
      padding: 2rem;
    }

    .payment-methods {
      display: grid;
      grid-template-columns: 1fr;
      gap: 1rem;
      margin-top: 1rem;
    }

    .payment-method-option {
      display: flex;
      align-items: center;
      padding: 1rem;
      border: 2px solid #e9ecef;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s ease;
      position: relative;
    }

    .payment-method-option:hover {
      border-color: #007bff;
      background: #f8f9fa;
    }

    .payment-method-option.selected {
      border-color: #007bff;
      background: #e3f2fd;
    }

    .payment-icon {
      font-size: 1.5rem;
      margin-right: 1rem;
      color: #007bff;
    }

    .method-label {
      flex: 1;
      font-weight: 500;
    }

    .selected-icon {
      color: #28a745;
      font-size: 1.2rem;
    }

    .payment-details {
      margin-top: 1.5rem;
      padding: 1rem;
      background: #f8f9fa;
      border-radius: 8px;
    }

    .payment-actions {
      display: flex;
      justify-content: space-between;
      margin-top: 2rem;
      gap: 1rem;
    }

    .btn-lg {
      padding: 0.75rem 2rem;
      font-size: 1.1rem;
    }

    @media (max-width: 768px) {
      .payment-actions {
        flex-direction: column;
      }

      .payment-methods {
        grid-template-columns: 1fr;
      }
    }
  `]
})
export class PaymentComponent implements OnInit {
  paymentForm: FormGroup;
  bookingData: any = null;
  selectedPaymentMethod: PaymentMethod = PaymentMethod.CREDIT_CARD;
  paymentReference: string = '';
  processing = false;
  bookingId: number | null = null; // Fixed: Changed from string to number
  useBackend: boolean = false;

  paymentMethods = [
    { value: PaymentMethod.CREDIT_CARD, label: 'Credit Card', icon: 'fas fa-credit-card' },
    { value: PaymentMethod.DEBIT_CARD, label: 'Debit Card', icon: 'fas fa-credit-card' },
    { value: PaymentMethod.NET_BANKING, label: 'Net Banking', icon: 'fas fa-university' },
    { value: PaymentMethod.UPI, label: 'UPI', icon: 'fas fa-mobile-alt' },
    { value: PaymentMethod.DIGITAL_WALLET, label: 'Digital Wallet', icon: 'fas fa-wallet' }
  ];

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private bookingService: BookingService,
    private notificationService: NotificationService,
    private passengerNotificationService: PassengerNotificationService // Added
  ) {
    this.paymentForm = this.fb.group({
      paymentMethod: [PaymentMethod.CREDIT_CARD, Validators.required]
    });

    this.paymentReference = this.bookingService.generatePaymentReference();
  }

  ngOnInit(): void {
    // Get booking data from navigation state or query params
    const navigation = this.router.getCurrentNavigation();
    if (navigation?.extras.state) {
      this.bookingData = navigation.extras.state['bookingData'];
      this.bookingId = navigation.extras.state['bookingId'];
      this.useBackend = navigation.extras.state['useBackend'];
    }

    // If no booking data, redirect back to search
    if (!this.bookingData) {
      this.notificationService.showError('No booking data found. Please start the booking process again.');
      this.router.navigate(['/passenger/search']);
      return;
    }

    console.log('Payment component received booking data:', this.bookingData);
  }

  selectPaymentMethod(method: PaymentMethod): void {
    this.selectedPaymentMethod = method;
    this.paymentForm.patchValue({ paymentMethod: method });
  }

  processPayment(): void {
    if (!this.paymentForm.valid || !this.bookingData) {
      return;
    }

    this.processing = true;

    // Create payment request
    const paymentRequest: PaymentRequest = {
      paymentMethod: this.selectedPaymentMethod,
      paymentReference: this.paymentReference
    } as any;

    if (this.useBackend && this.bookingId) {
      // Process payment through backend
      this.bookingService.processPassengerPayment(this.bookingId, paymentRequest).subscribe({
        next: (response: any) => {
          this.processing = false;
          if (response?.success && response.booking) {
            // Backend payment successful
            const confirmedBooking = {
              ...response.booking,
              flightDetails: this.bookingData.flightDetails
            };

            this.notificationService.showSuccess('Payment successful! Your booking is confirmed.');
            // Trigger immediate notification refresh so bell updates without manual refresh
            this.passengerNotificationService.triggerRefresh();

            // Navigate to booking confirmation
            this.router.navigate(['/passenger/booking-confirmation'], {
              state: { confirmedBooking: confirmedBooking }
            });
          } else {
            this.notificationService.showError(response?.message || 'Payment processing failed');
            this.processing = false;
          }
        },
        error: (error) => {
          this.processing = false;
          console.error('Payment processing failed:', error);
          this.notificationService.showError(
            error?.error?.message ||
            error?.message ||
            'Payment processing failed. Please try again.'
          );
        }
      });
    } else {
      // This should not happen anymore since we removed local mode
      this.notificationService.showError('Invalid booking state. Please start the booking process again.');
      this.router.navigate(['/passenger/search']);
    }
  }

  goBack(): void {
    this.router.navigate(['/passenger/flight-booking'], {
      queryParams: {
        flightId: this.bookingData?.flightId,
        passengers: this.bookingData?.seatsBooked || this.bookingData?.seatsRequested,
        travelClass: this.bookingData?.travelClass
      }
    });
  }

  formatPrice(price: number): string {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      minimumFractionDigits: 0
    }).format(price || 0);
  }
}
