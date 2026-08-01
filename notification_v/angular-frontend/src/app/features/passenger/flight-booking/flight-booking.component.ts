import { Component, OnInit, ChangeDetectionStrategy, ChangeDetectorRef } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule, FormArray } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { BookingService } from '../../../core/services/booking.service';
import { FlightSearchService } from '../../../core/services/flight-search.service';
import { NotificationService } from '../../../core/services/notification.service';
import { AuthService } from '../../../core/services/auth.service';
import { BookingRequest, PaymentRequest, PaymentMethod } from '../../../core/models/booking.model';
import { Flight } from '../../../core/models/flight.model';
import { PassengerNotificationService } from '../../../core/services/passenger-notification.service'; // Added

@Component({
  selector: 'app-flight-booking',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="flight-booking booking-container">
      <div class="container">
        <!-- Progress Steps -->
        <div class="booking-progress">
          <div class="progress-steps">
            <div class="step" [class.active]="currentStep === 1" [class.completed]="currentStep > 1">
              <div class="step-number">1</div>
              <div class="step-label">Passenger Details</div>
            </div>
            <div class="step" [class.active]="currentStep === 2" [class.completed]="currentStep > 2">
              <div class="step-number">2</div>
              <div class="step-label">Review & Confirm</div>
            </div>
            <div class="step" [class.active]="currentStep === 3" [class.completed]="currentStep > 3">
              <div class="step-number">3</div>
              <div class="step-label">Payment</div>
            </div>
            <div class="step" [class.active]="currentStep === 4">
              <div class="step-number">4</div>
              <div class="step-label">Confirmation</div>
            </div>
          </div>
        </div>

        <div class="booking-content">
          <!-- Flight Summary -->
          <div class="flight-summary-card" *ngIf="flightDetails">
            <h5>Flight Summary</h5>
            <div class="flight-summary">
              <div class="flight-route">
                <span class="route">{{ flightDetails.originCity }} → {{ flightDetails.destinationCity }}</span>
                <span class="flight-number">{{ flightDetails.flightNumber }}</span>
              </div>
              <div class="flight-time">
                <span>{{ formatDateTime(flightDetails.departureTime) }}</span>
                <span class="arrow">→</span>
                <span>{{ formatDateTime(flightDetails.arrivalTime) }}</span>
              </div>
              <div class="booking-summary">
                <span>{{ passengers }} {{ passengers === 1 ? 'Passenger' : 'Passengers' }}</span>
                <span class="separator">•</span>
                <span>{{ selectedClassDetails?.displayName || travelClass }}</span>
                <span class="separator">•</span>
                <span class="total-price">{{ formattedTotalPriceIncl }}</span>
              </div>
            </div>
          </div>

          <!-- Step 1: Passenger Details -->
          <div class="booking-step" *ngIf="currentStep === 1">
            <div class="step-card">
              <h4>Passenger Information</h4>
              <form [formGroup]="passengerForm" class="passenger-form">
                <div class="row">
                  <div class="col-md-6">
                    <div class="form-group">
                      <label for="passengerName">Full Name *</label>
                      <input
                        type="text"
                        id="passengerName"
                        formControlName="passengerName"
                        class="form-control"
                        placeholder="Enter full name as per ID"
                        [class.is-invalid]="passengerName?.invalid && passengerName?.touched">
                      <div *ngIf="passengerName?.invalid && passengerName?.touched" class="invalid-feedback">
                        <small *ngIf="passengerName?.errors?.['required']">Full name is required</small>
                        <small *ngIf="passengerName?.errors?.['minlength']">Name must be at least 2 characters</small>
                        <small *ngIf="passengerName?.errors?.['pattern']">Only letters and spaces allowed</small>
                      </div>
                    </div>
                  </div>
                  <div class="col-md-6">
                    <div class="form-group">
                      <label for="passengerEmail">Email Address *</label>
                      <input
                        type="email"
                        id="passengerEmail"
                        formControlName="passengerEmail"
                        class="form-control"
                        placeholder="Enter email address"
                        [class.is-invalid]="passengerEmail?.invalid && passengerEmail?.touched">
                      <div *ngIf="passengerEmail?.invalid && passengerEmail?.touched" class="invalid-feedback">
                        <small *ngIf="passengerEmail?.errors?.['required']">Email is required</small>
                        <small *ngIf="passengerEmail?.errors?.['email']">Please enter a valid email</small>
                      </div>
                    </div>
                  </div>
                </div>

                <div class="row">
                  <div class="col-md-6">
                    <div class="form-group">
                      <label for="passengerPhone">Phone Number *</label>
                      <input
                        type="tel"
                        id="passengerPhone"
                        formControlName="passengerPhone"
                        class="form-control"
                        placeholder="Enter 10-digit phone number"
                        [class.is-invalid]="passengerPhone?.invalid && passengerPhone?.touched">
                      <div *ngIf="passengerPhone?.invalid && passengerPhone?.touched" class="invalid-feedback">
                        <small *ngIf="passengerPhone?.errors?.['required']">Phone number is required</small>
                        <small *ngIf="passengerPhone?.errors?.['pattern']">Please enter a valid 10-digit phone number</small>
                      </div>
                    </div>
                  </div>
                  <div class="col-md-6">
                    <div class="form-group">
                      <label for="seatsBooked">Number of Seats</label>
                      <select id="seatsBooked" formControlName="seatsBooked" class="form-control">
                        <option *ngFor="let i of [1,2,3,4,5,6,7,8,9]" [value]="i">{{ i }}</option>
                      </select>
                    </div>
                  </div>
                </div>

                <div class="form-group">
                  <label for="travelClass">Travel Class</label>
                  <select id="travelClass" formControlName="travelClass" class="form-control" (change)="onClassChange()">
                    <option *ngFor="let tc of cachedTravelClasses" [value]="tc.value">
                      {{ tc.label }} - {{ tc.description }}
                    </option>
                  </select>
                </div>

                <!-- Additional Passengers -->
                <div formArrayName="additionalPassengers" *ngIf="(passengerForm.get('seatsBooked')?.value||1) > 1" class="additional-passengers mt-4">
                  <h5>Additional Passengers</h5>
                  <div *ngFor="let ap of additionalPassengers.controls; let i = index" [formGroupName]="i" class="additional-passenger-card">
                    <h6>Passenger {{ i + 2 }}</h6>
                    <div class="row g-3">
                      <div class="col-md-4">
                        <label class="form-label">Name *</label>
                        <input type="text" formControlName="name" class="form-control" [class.is-invalid]="ap.get('name')?.invalid && ap.get('name')?.touched">
                        <div *ngIf="ap.get('name')?.invalid && ap.get('name')?.touched" class="invalid-feedback">
                          <small *ngIf="ap.get('name')?.errors?.['required']">Name required</small>
                          <small *ngIf="ap.get('name')?.errors?.['minlength']">Min 2 chars</small>
                          <small *ngIf="ap.get('name')?.errors?.['pattern']">Letters & spaces only</small>
                        </div>
                      </div>
                      <div class="col-md-4">
                        <label class="form-label">Email *</label>
                        <input type="email" formControlName="email" class="form-control" [class.is-invalid]="ap.get('email')?.invalid && ap.get('email')?.touched">
                        <div *ngIf="ap.get('email')?.invalid && ap.get('email')?.touched" class="invalid-feedback">
                          <small *ngIf="ap.get('email')?.errors?.['required']">Email required</small>
                          <small *ngIf="ap.get('email')?.errors?.['email']">Invalid email</small>
                        </div>
                      </div>
                      <div class="col-md-4">
                        <label class="form-label">Phone</label>
                        <input type="tel" formControlName="phone" class="form-control" [class.is-invalid]="ap.get('phone')?.invalid && ap.get('phone')?.touched">
                        <div *ngIf="ap.get('phone')?.invalid && ap.get('phone')?.touched" class="invalid-feedback">
                          <small *ngIf="ap.get('phone')?.errors?.['pattern']">Invalid phone</small>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>

                <div class="step-actions">
                  <button (click)="goBack()" class="btn btn-outline-secondary">
                    <i class="fas fa-arrow-left me-2"></i>Back to Search
                  </button>
                  <button
                    (click)="nextStep()"
                    [disabled]="!canProceed()"
                    class="btn btn-primary">
                    Continue <i class="fas fa-arrow-right ms-2"></i>
                  </button>
                </div>
              </form>
            </div>
          </div>

          <!-- Step 2: Review -->
          <div class="booking-step" *ngIf="currentStep === 2">
            <div class="step-card">
              <h4>Review Your Booking</h4>
              <div class="booking-review">
                <div class="review-section">
                  <h6>Passenger Details</h6>
                  <div class="detail-row">
                    <span class="label">Primary Passenger:</span>
                    <span class="value">{{ passengerForm.get('passengerName')?.value }}</span>
                  </div>
                  <div class="detail-row" *ngIf="(passengerForm.get('seatsBooked')?.value||1) > 1">
                    <span class="label">Total Passengers:</span>
                    <span class="value">{{ passengerForm.get('seatsBooked')?.value }}</span>
                  </div>
                  <div class="detail-row passengers-list" *ngIf="additionalPassengers.length > 0">
                    <span class="label">Passenger List:</span>
                    <span class="value">
                      1. {{ passengerForm.get('passengerName')?.value }}
                      <ng-container *ngFor="let ap of additionalPassengers.controls; let i = index">
                        <br>{{ i + 2 }}. {{ ap.get('name')?.value }}
                      </ng-container>
                    </span>
                  </div>
                  <div class="detail-row">
                    <span class="label">Email:</span>
                    <span class="value">{{ passengerForm.get('passengerEmail')?.value }}</span>
                  </div>
                  <div class="detail-row">
                    <span class="label">Phone:</span>
                    <span class="value">{{ passengerForm.get('passengerPhone')?.value }}</span>
                  </div>
                </div>

                <div class="review-section">
                  <h6>Fare Breakdown</h6>
                  <div class="detail-row">
                    <span class="label">Class:</span>
                    <span class="value">{{ classLabel }}</span>
                  </div>
                  <div class="detail-row">
                    <span class="label">Seats:</span>
                    <span class="value">{{ passengerForm.get('seatsBooked')?.value }}</span>
                  </div>
                  <div class="detail-row">
                    <span class="label">Base Price / Seat:</span>
                    <span class="value">{{ formattedUnitPriceBase }}</span>
                  </div>
                  <div class="detail-row" *ngIf="gstRate > 0">
                    <span class="label">GST ({{ gstRate*100 | number:'1.0-0' }}%) / Seat:</span>
                    <span class="value">{{ formattedUnitGst }}</span>
                  </div>
                  <div class="detail-row" *ngIf="gstRate > 0">
                    <span class="label">Price / Seat (Incl. GST):</span>
                    <span class="value">{{ formattedUnitPriceIncl }}</span>
                  </div>
                  <div class="detail-row" *ngIf="gstRate > 0">
                    <span class="label">Total GST:</span>
                    <span class="value">{{ formattedTotalGst }}</span>
                  </div>
                  <div class="detail-row">
                    <span class="label">Convenience Fee (Flat):</span>
                    <span class="value">{{ formattedConvenienceFee }}</span>
                  </div>
                  <div class="detail-row">
                    <span class="label">Base Total:</span>
                    <span class="value">{{ formattedTotalBase }}</span>
                  </div>
                  <div class="detail-row total emphasize">
                    <span class="label">Grand Total (Incl. GST + Convenience Fee):</span>
                    <span class="value">{{ formattedTotalPriceIncl }}</span>
                  </div>
                  <div class="tax-note" *ngIf="gstRate > 0">Price inclusive of GST and applicable convenience fee.</div>
                </div>
              </div>

              <div class="step-actions">
                <button (click)="previousStep()" class="btn btn-outline-secondary">
                  <i class="fas fa-arrow-left me-2"></i>Previous
                </button>
                <button (click)="createBooking()" [disabled]="loading" class="btn btn-primary">
                  <span *ngIf="loading" class="spinner-border spinner-border-sm me-2"></span>
                  Proceed to Payment <i class="fas fa-credit-card ms-2"></i>
                </button>
              </div>
            </div>
          </div>

          <!-- Step 3: Payment -->
          <div class="booking-step" *ngIf="currentStep === 3">
            <div class="step-card">
              <h4>Payment Information</h4>
              <div class="payment-amount-card">
                <h5>Amount to Pay (Incl. Taxes): {{ formattedTotalPriceIncl }}</h5>
                <div class="mini-breakdown">
                  <div>Base: {{ formattedTotalBase }}</div>
                  <div *ngIf="gstRate>0">GST: {{ formattedTotalGst }}</div>
                  <div>Convenience Fee: {{ formattedConvenienceFee }}</div>
                </div>
              </div>

              <form [formGroup]="paymentForm" (ngSubmit)="processPayment()" class="payment-form">
                <div class="form-group">
                  <label>Payment Method</label>
                  <div class="payment-methods">
                    <div *ngFor="let method of cachedPaymentMethods" class="payment-method" [class.selected]="selectedPaymentMethod === method.value" (click)="selectPaymentMethod(method.value)">
                      <i [ngClass]="method.icon"></i>
                      <span>{{ method.label }}</span>
                    </div>
                  </div>
                </div>

                <div class="step-actions">
                  <button (click)="previousStep()" class="btn btn-outline-secondary" type="button">
                    <i class="fas fa-arrow-left me-2"></i>Previous
                  </button>
                  <button type="submit" [disabled]="!paymentForm.valid || loading" class="btn btn-success btn-lg">
                    <span *ngIf="loading" class="spinner-border spinner-border-sm me-2"></span>
                    <i *ngIf="!loading" class="fas fa-lock me-2"></i>
                    {{ loading ? 'Processing...' : 'Proceed to Payment' }}
                  </button>
                </div>
              </form>
            </div>
          </div>

          <!-- Step 4: Confirmation -->
          <div class="booking-step" *ngIf="currentStep === 4 && confirmedBooking">
            <div class="step-card confirmation-card">
              <div class="confirmation-header">
                <i class="fas fa-check-circle text-success"></i>
                <h3>Booking Confirmed!</h3>
                <p>Your flight has been successfully booked</p>
              </div>

              <div class="booking-details-card">
                <h5>Booking Details</h5>
                <div class="confirmation-details">
                  <div class="detail-row">
                    <span class="label">Booking Reference:</span>
                    <span class="value booking-ref">{{ confirmedBooking.bookingReference }}</span>
                  </div>
                  <div class="detail-row" *ngIf="confirmedBooking.paymentReference">
                    <span class="label">Payment Reference:</span>
                    <span class="value">{{ confirmedBooking.paymentReference }}</span>
                  </div>
                  <div class="detail-row">
                    <span class="label">Flight:</span>
                    <span class="value">{{ confirmedBooking.flightDetails?.flightNumber }}</span>
                  </div>
                  <div class="detail-row">
                    <span class="label">Route:</span>
                    <span class="value">{{ getFlightRoute() }}</span>
                  </div>
                  <div class="detail-row">
                    <span class="label">Passenger:</span>
                    <span class="value">{{ confirmedBooking.passengerName }}</span>
                  </div>
                  <div class="detail-row">
                    <span class="label">Class:</span>
                    <span class="value">{{ confirmedBooking.travelClass }}</span>
                  </div>
                  <div class="detail-row">
                    <span class="label">Seats:</span>
                    <span class="value">{{ confirmedBooking.seatsBooked }}</span>
                  </div>
                  <div class="detail-row total">
                    <span class="label">Total Paid:</span>
                    <span class="value">{{ formatPrice(confirmedBooking.totalAmount) }}</span>
                  </div>
                </div>
              </div>

              <div class="confirmation-actions">
                <button (click)="downloadTicket()" class="btn btn-primary">
                  <i class="fas fa-download me-2"></i>Download E-Ticket
                </button>
                <button (click)="goToBookings()" class="btn btn-outline-primary">
                  <i class="fas fa-list me-2"></i>Go to My Bookings
                </button>
                <button (click)="searchNewFlight()" class="btn btn-outline-secondary">
                  <i class="fas fa-search me-2"></i>Book Another Flight
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  styleUrl: './flight-booking.component.scss'
})
export class FlightBookingComponent implements OnInit {
  passengerForm: FormGroup;
  paymentForm: FormGroup;

  currentStep = 1;
  flightId: number = 0;
  passengers: number = 1;
  travelClass: string = 'ECONOMY';

  flightDetails: Flight | null = null;
  selectedClassDetails: any = null;
  bookingId: number | null = null;
  confirmedBooking: any = null;

  loading = false;

  selectedPaymentMethod = PaymentMethod.CREDIT_CARD;

  // Add missing bookingData property
  bookingData: any = {};

  passengerBookingFlow = false; // true when using new passenger endpoint requiring payment
  autoPay = false; // disable auto payment so user sees payment step
  autoPayInProgress = false;

  cachedPaymentMethods: any[] = [];
  cachedTravelClasses: any[] = [];
  formattedTotalPrice = '';
  formattedUnitPrice = '';
  classLabel = '';

  localMode = false; // true when using local fallback booking

  // new provisional reference before persistence
  provisionalId: string | null = null;
  paymentAutoTriggered = false;

  gstRate = 0; // dynamic based on class
  unitGst = 0;
  totalGst = 0;
  unitPriceIncl = 0;
  totalPriceIncl = 0; // now includes GST + convenience fee
  convenienceFee = 350; // flat per booking
  totalConvenienceFee = 0;

  formattedUnitPriceBase = '';
  formattedUnitGst = '';
  formattedUnitPriceIncl = '';
  formattedTotalBase = '';
  formattedTotalGst = '';
  formattedTotalPriceIncl = '';
  formattedConvenienceFee = '';

  get paymentMethods() {
    return this.bookingService.getPaymentMethods();
  }

  get travelClasses() {
    return this.flightSearchService.getTravelClasses();
  }

  constructor(
    private readonly fb: FormBuilder,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly bookingService: BookingService,
    private readonly flightSearchService: FlightSearchService,
    private readonly notificationService: NotificationService,
    private readonly authService: AuthService,
    private readonly cdr: ChangeDetectorRef,
    private readonly passengerNotificationService: PassengerNotificationService // Added
  ) {
    this.passengerForm = this.fb.group({
      passengerName: ['', [Validators.required, Validators.minLength(2), Validators.pattern(/^[A-Za-z ]+$/)]],
      passengerEmail: ['', [Validators.required, Validators.email]],
      passengerPhone: ['', [Validators.required, Validators.pattern(/^[\d]{10}$/)]],
      seatsBooked: [1, [Validators.required, Validators.min(1)]],
      travelClass: [this.travelClass, Validators.required],
      additionalPassengers: this.fb.array([]) // restored multi-passenger array
    });

    this.paymentForm = this.fb.group({
      paymentMethod: [PaymentMethod.CREDIT_CARD, Validators.required]
    });
  }

  get additionalPassengers(): FormArray { return this.passengerForm.get('additionalPassengers') as FormArray; }

  private syncAdditionalPassengerForms(): void {
    const seats = this.passengerForm.get('seatsBooked')?.value || 1;
    const need = Math.max(seats - 1, 0);
    // add
    while (this.additionalPassengers.length < need) {
      this.additionalPassengers.push(this.fb.group({
        name: ['', [Validators.required, Validators.minLength(2), Validators.pattern(/^[A-Za-z ]+$/)]],
        email: ['', [Validators.required, Validators.email]],
        phone: ['', [Validators.pattern(/^[\d]{10}$/)]]
      }));
    }
    // remove
    while (this.additionalPassengers.length > need) {
      this.additionalPassengers.removeAt(this.additionalPassengers.length - 1);
    }
  }

  ngOnInit(): void {
    // initialize cached arrays once
    this.cachedPaymentMethods = this.bookingService.getPaymentMethods();
    this.cachedTravelClasses = this.flightSearchService.getTravelClasses();

    this.route.queryParams.subscribe(params => {
      this.flightId = +params['flightId'];
      this.passengers = +params['passengers'] || 1;
      this.travelClass = params['travelClass'] || 'ECONOMY';

      this.passengerForm.patchValue({
        seatsBooked: this.passengers,
        travelClass: this.travelClass
      });

      this.loadFlightDetails();
    });

    this.passengerForm.valueChanges.subscribe(() => {
      this.recomputePricing();
    });

    this.passengerForm.get('seatsBooked')?.valueChanges.subscribe(val => {
      this.passengers = val; // keep display count
      this.syncAdditionalPassengerForms();
      this.recomputePricing();
      this.cdr.markForCheck();
    });
    // trigger initial sync
    this.syncAdditionalPassengerForms();
  }

  loadFlightDetails(): void {
    this.loading = true;
    this.flightSearchService.getFlightDetails(this.flightId).subscribe({
      next: (response) => {
        this.loading = false;
        if (response.success && response.data) {
          this.flightDetails = response.data;
          this.updateSelectedClassDetails();
        } else {
          this.notificationService.showError('Error loading flight details');
          this.router.navigate(['/passenger/search']);
        }
      },
      error: (error) => {
        this.loading = false;
        this.notificationService.showError('Error loading flight details');
        this.router.navigate(['/passenger/search']);
      }
    });
  }

  updateSelectedClassDetails(): void {
    if (!this.flightDetails) return;
    const selected = this.passengerForm.get('travelClass')?.value;
    const price = this.getPriceForClass(selected, this.flightDetails);
    const labelObj = this.cachedTravelClasses.find(c => c.value === selected);
    this.selectedClassDetails = { price, displayName: labelObj?.label || selected };
    this.recomputePricing();
  }

  private getPriceForClass(travelClass: string, flight: Flight): number {
    if (!flight) return 0;
    switch (travelClass) {
      case 'BUSINESS': return flight.businessPrice || 0;
      case 'FIRST_CLASS': return flight.firstClassPrice || 0;
      case 'ECONOMY':
      default: return flight.economyPrice || 0;
    }
  }

  private recomputePricing(): void {
    const seatsRaw = this.passengerForm.get('seatsBooked')?.value;
    const seats = typeof seatsRaw === 'string' ? Number.parseInt(seatsRaw, 10) : seatsRaw || 1;
    const baseUnit = this.selectedClassDetails?.price || 0;
    this.gstRate = this.computeGstRate(this.passengerForm.get('travelClass')?.value);
    this.unitGst = this.roundMoney(baseUnit * this.gstRate);
    this.unitPriceIncl = baseUnit + this.unitGst; // excl. convenience
    const baseTotal = baseUnit * seats;
    this.totalGst = this.roundMoney(this.unitGst * seats);
    this.totalConvenienceFee = this.convenienceFee; // flat, not per seat
    this.totalPriceIncl = this.roundMoney(baseTotal + this.totalGst + this.totalConvenienceFee);

    // formatted fields
    this.formattedUnitPriceBase = this.formatPrice(baseUnit);
    this.formattedUnitGst = this.formatPrice(this.unitGst);
    this.formattedUnitPriceIncl = this.formatPrice(this.unitPriceIncl);
    this.formattedTotalBase = this.formatPrice(baseTotal);
    this.formattedTotalGst = this.formatPrice(this.totalGst);
    this.formattedConvenienceFee = this.formatPrice(this.totalConvenienceFee);
    this.formattedTotalPriceIncl = this.formatPrice(this.totalPriceIncl);

    // existing summaries kept for backward compatibility
    this.formattedUnitPrice = this.formattedUnitPriceBase; // preserve old variable meaning (base)
    this.formattedTotalPrice = this.formattedTotalPriceIncl; // now show inclusive in old total display contexts
    this.classLabel = this.getClassLabel(this.passengerForm.get('travelClass')?.value);
  }

  private computeGstRate(travelClass: string): number {
    if (!travelClass) return 0;
    switch (travelClass) {
      case 'ECONOMY': return 0.05;
      case 'BUSINESS':
      case 'FIRST_CLASS': return 0.18;
      default: return 0.05; // fallback minimal
    }
  }

  private roundMoney(val: number): number { return Math.round((val + Number.EPSILON) * 100) / 100; }

  nextStep(): void {
    if (this.canProceed()) {
      this.currentStep++;
    }
  }

  previousStep(): void {
    if (this.currentStep > 1) {
      this.currentStep--;
    }
  }

  canProceed(): boolean {
    if (this.currentStep === 1) {
      if (!this.passengerForm.valid) return false;
      // ensure each additional passenger has required fields
      for (const ctrl of this.additionalPassengers.controls) {
        if (ctrl.invalid) return false;
      }
      return true;
    }
    if (this.currentStep === 2) return true;
    return false;
  }

  onClassChange(): void {
    this.updateSelectedClassDetails();
  }

  selectPaymentMethod(method: string | PaymentMethod): void {
    const paymentMethod = typeof method === 'string' ? method as PaymentMethod : method;
    this.selectedPaymentMethod = paymentMethod;
    this.paymentForm.patchValue({ paymentMethod: paymentMethod });
    // Removed auto payment trigger; user must click the payment button explicitly.
  }

  private isPassengerAuthenticated(): boolean {
    // Use auth service current user if available; fall back to localStorage
    try {
      const stored = localStorage.getItem('currentUser');
      const user = stored ? JSON.parse(stored) : null;
      const role: string = (user?.role || '').toString().toUpperCase();
      // Accept variations like PASSENGER, ROLE_PASSENGER
      return !!this.authService.getToken() && role.includes('PASSENGER');
    } catch { return false; }
  }

  createBooking(): void {
    if (!this.passengerForm.valid) return;
    if (this.flightDetails) {
      const seatsRequested = this.passengerForm.get('seatsBooked')?.value || 1;
      const cls = this.passengerForm.get('travelClass')?.value;
      const available = this.getAvailableSeatsForClass(cls, this.flightDetails);
      if (available !== null && seatsRequested > available) {
        this.notificationService.showError(`Only ${available} seat(s) available in selected class.`);
        return;
      }
    }
    // Ensure form array matches seat count before reading values
    this.syncAdditionalPassengerForms();
    this.loading = true;
    const seatsRaw = this.passengerForm.get('seatsBooked')?.value;
    const seatsBooked = typeof seatsRaw === 'string' ? Number.parseInt(seatsRaw, 10) : seatsRaw;
    const travelClass = this.passengerForm.get('travelClass')?.value;
    const bookingRequest: BookingRequest = {
      flightId: this.flightId,
      passengerName: this.passengerForm.get('passengerName')?.value,
      passengerEmail: this.passengerForm.get('passengerEmail')?.value,
      passengerPhone: this.passengerForm.get('passengerPhone')?.value,
      seatsBooked: seatsBooked,
      travelClass: travelClass
    } as any;
    const passengersPayload: any[] = [];
    passengersPayload.push({ name: this.passengerForm.get('passengerName')?.value, email: this.passengerForm.get('passengerEmail')?.value, phone: this.passengerForm.get('passengerPhone')?.value });
    this.additionalPassengers.controls.forEach(ctrl => {
      passengersPayload.push({ name: ctrl.get('name')?.value, email: ctrl.get('email')?.value, phone: ctrl.get('phone')?.value });
    });
    if (passengersPayload.length !== seatsBooked) {
      (bookingRequest as any).seatsBooked = passengersPayload.length;
    }
    (bookingRequest as any).passengers = passengersPayload;
    console.log('[FlightBooking] Submitting provisional booking request', bookingRequest);
    this.bookingService.createPassengerBooking(bookingRequest).subscribe({
      next: (response: any) => {
        this.loading = false;
        if (response?.success && (response.provisionalId || response.bookingPreview)) {
          this.provisionalId = response.provisionalId || null;
          this.passengerBookingFlow = true;
          const preview = response.bookingPreview || {};
          this.bookingData = {
            ...preview,
            flightDetails: this.flightDetails,
            unitPrice: this.getUnitPrice(),
            totalAmount: preview.totalAmount || this.getTotalPrice(),
            convenienceFee: preview.convenienceFee || this.convenienceFee,
            gstAmount: preview.gstAmount || this.totalGst
          };
          this.currentStep = 3; // move to payment step
          if (!this.paymentForm.get('paymentMethod')?.value) {
            this.paymentForm.patchValue({ paymentMethod: this.selectedPaymentMethod });
          }
          console.log('[FlightBooking] Provisional booking created, provisionalId=', this.provisionalId, ' currentStep=', this.currentStep);
          // Force change detection in case OnPush strategy didn't pick up async state changes
          this.cdr.markForCheck();
          setTimeout(() => { // ensure view updates even if zone/macrotask boundary issues
            try { this.cdr.detectChanges(); } catch {}
          }, 0);
        } else {
          this.notificationService.showError(response?.message || 'Booking failed');
          this.cdr.markForCheck();
        }
      },
      error: (error) => {
        this.loading = false;
        console.error('Provisional booking creation failed:', error);
        this.notificationService.showError(error?.error?.message || error?.message || 'Booking failed. Please try again.');
        this.cdr.markForCheck();
      }
    });
  }

  processPayment(): void {
    if (this.localMode) { this.finalizeLocalPayment(); return; }
    // Guard
    if (this.loading) return;
    // Provisional flow
    if (this.provisionalId && !this.bookingId) {
      this.loading = true;
      const paymentRequest: PaymentRequest = {
        paymentMethod: this.paymentForm.get('paymentMethod')?.value,
        paymentReference: this.bookingService.generatePaymentReference()
      } as any;
      console.log('[FlightBooking] Processing provisional payment', { provisionalId: this.provisionalId, paymentRequest });
      this.bookingService.processProvisionalPayment(this.provisionalId, paymentRequest).subscribe({
        next: (resp: any) => {
          this.loading = false;
          if (resp?.success && resp.booking) {
            const bookingResp = resp.booking;
            this.confirmedBooking = {
              ...bookingResp,
              paymentReference: bookingResp.paymentReference || paymentRequest.paymentReference,
              flightDetails: this.flightDetails
            };
            this.bookingId = bookingResp.bookingId;
            // Trigger notification refresh burst so navbar updates automatically
            this.passengerNotificationService.triggerRefresh();
            this.notificationService.showSuccess('Payment successful & booking confirmed!');
            this.currentStep = 4;
            this.paymentAutoTriggered = false;
            this.cdr.markForCheck();
          } else {
            this.notificationService.showError(resp?.message || 'Payment failed');
            this.paymentAutoTriggered = false; // allow retry
            this.cdr.markForCheck();
          }
        },
        error: err => {
          this.loading = false;
          console.error('[FlightBooking] Provisional payment error', err);
          this.notificationService.showError(err?.error?.message || 'Payment failed');
          this.paymentAutoTriggered = false;
          this.cdr.markForCheck();
        }
      });
      return;
    }
    // Legacy persisted booking flow
    if (!this.bookingId) return;
    this.loading = true;
    const paymentRequest: PaymentRequest = {
      paymentMethod: this.paymentForm.get('paymentMethod')?.value,
      paymentReference: this.bookingService.generatePaymentReference()
    } as any;
    this.bookingService.processPassengerPayment(this.bookingId, paymentRequest).subscribe({
      next: (response: any) => {
        this.loading = false;
        if (response?.success && response.booking) {
          const b = response.booking;
            this.confirmedBooking = {
              ...b,
              paymentReference: b.paymentReference || paymentRequest.paymentReference,
              flightDetails: this.flightDetails
            };
          // Trigger notification refresh after legacy payment success
          this.passengerNotificationService.triggerRefresh();
          this.notificationService.showSuccess('Payment successful!');
          this.currentStep = 4;
          this.paymentAutoTriggered = false;
          this.cdr.markForCheck();
        } else {
          this.notificationService.showError(response?.message || 'Payment failed – confirming locally.');
          this.paymentAutoTriggered = false;
          this.finalizeLocalPayment();
          this.cdr.markForCheck();
        }
      },
      error: () => {
        this.loading = false;
        this.notificationService.showWarning('Remote payment failed – confirming locally.');
        this.paymentAutoTriggered = false;
        this.finalizeLocalPayment();
        this.cdr.markForCheck();
      }
    });
  }

  private finalizeLocalPayment() {
    if (!this.confirmedBooking) return;
    const paymentRef = this.bookingService.generatePaymentReference();
    this.confirmedBooking.paymentReference = paymentRef;
    this.confirmedBooking.paymentStatus = 'COMPLETED';
    this.confirmedBooking.bookingStatus = 'CONFIRMED';
    this.notificationService.showSuccess('Booking confirmed locally. Ref: ' + paymentRef);
    // Trigger notification refresh even for local finalize (in case backend still produced one)
    this.passengerNotificationService.triggerRefresh();
    this.currentStep = 4;
    this.paymentAutoTriggered = false;
    this.cdr.markForCheck();
  }

  // Utility methods
  private getAvailableSeatsForClass(cls: string, flight: Flight): number | null {
    switch (cls) {
      case 'ECONOMY': return flight.availableEconomySeats ?? null;
      case 'BUSINESS': return flight.availableBusinessSeats ?? null;
      case 'FIRST_CLASS': return flight.availableFirstClassSeats ?? null;
      default: return null;
    }
  }

  getTotalPrice(): number {
    // Total price inclusive of GST + convenience fee
    if (!this.selectedClassDetails) return 0;
    return this.totalPriceIncl || 0;
  }

  getUnitPrice(): number {
    return this.unitPriceIncl || (this.selectedClassDetails?.price || 0);
  }

  getClassLabel(classValue: string): string {
    const travelClass = this.travelClasses.find(tc => tc.value === classValue);
    return travelClass?.label || classValue;
  }

  formatPrice(price: number): string {
    return this.bookingService.formatPrice(price);
  }

  formatDateTime(dateTime: string): string {
    return new Date(dateTime).toLocaleString('en-IN', {
      weekday: 'short',
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  goBack(): void {
    this.router.navigate(['/passenger/search']);
  }

  downloadTicket(): void {
    if (!this.confirmedBooking) {
      this.notificationService.showWarning('No confirmed booking to download');
      return;
    }
    const status = (this.confirmedBooking.bookingStatus || '').toUpperCase();
    if (status !== 'CONFIRMED') {
      this.notificationService.showInfo('Ticket not available until booking is confirmed');
      return;
    }
    const bookingId = this.confirmedBooking.bookingId || this.confirmedBooking.id;
    if (!bookingId) {
      this.notificationService.showError('Missing booking ID');
      return;
    }
    this.notificationService.showInfo('Downloading e-ticket...');
    this.bookingService.downloadPassengerTicket(bookingId).subscribe({
      next: (blob: Blob) => {
        const isPdf = blob && (blob.type === 'application/pdf' || /pdf/i.test((blob as any)?.type));
        if (!isPdf) {
          // Attempt to parse error JSON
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
        const ref = this.confirmedBooking.bookingReference || 'ticket';
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `E-Ticket-${ref}.pdf`;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        window.URL.revokeObjectURL(url);
        this.notificationService.showSuccess('E-ticket downloaded');
      },
      error: err => {
        if (err?.status === 409) {
          this.notificationService.showInfo('Ticket is being prepared. Try again in a few seconds.');
          return;
        }
        if (err?.error instanceof Blob) {
          (err.error as Blob).text().then(t => {
            try {
              const json = JSON.parse(t);
              this.notificationService.showError(json.message || 'Failed to download ticket');
            } catch {
              this.notificationService.showError('Failed to download ticket');
            }
          });
        } else {
          this.notificationService.showError(err?.error?.message || 'Failed to download ticket');
        }
      }
    });
  }

  goToBookings(): void {
    this.router.navigate(['/passenger/bookings']);
  }

  searchNewFlight(): void {
    this.router.navigate(['/passenger/search']);
  }

  // Form getters
  get passengerName() { return this.passengerForm.get('passengerName'); }
  get passengerEmail() { return this.passengerForm.get('passengerEmail'); }
  get passengerPhone() { return this.passengerForm.get('passengerPhone'); }

  getFlightRoute(): string {
    const fd: any = this.confirmedBooking?.flightDetails || this.flightDetails;
    if (!fd) return '';
    if (fd.route && typeof fd.route === 'string') return fd.route;
    if (fd.route && fd.route.origin && fd.route.destination) {
      return `${fd.route.origin} → ${fd.route.destination}`;
    }
    if (fd.originCity && fd.destinationCity) {
      return `${fd.originCity} → ${fd.destinationCity}`;
    }
    if (fd.origin && fd.destination) {
      return `${fd.origin} → ${fd.destination}`;
    }
    return '';
  }
}
