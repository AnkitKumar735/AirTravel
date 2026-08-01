import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { FlightAdminService, UpdateFlightRequest } from '../../../core/services/flight-admin.service';
import { AircraftService } from '../../../core/services/aircraft.service';
import { CrewService } from '../../../core/services/crew.service';
import { NotificationService } from '../../../core/services/notification.service';
import { RouteService } from '../../../core/services/route.service';
import { Aircraft, Crew, Route } from '../../../core/models/common.model';
import { Flight, FlightStatus } from '../../../core/models/flight.model';
import { Subject, forkJoin, of } from 'rxjs';
import { takeUntil, catchError, finalize } from 'rxjs/operators';

@Component({
  selector: 'app-edit-flight',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="edit-flight-container">
      <div class="container">
        <!-- Page Header -->
        <div class="page-header">
          <div class="header-content">
            <h1>Edit Flight {{ currentFlight?.flightNumber }}</h1>
            <p>Update flight details and configuration</p>
            <div *ngIf="currentFlight" class="current-status">
              <span class="status-badge status-{{ currentFlight.status.toLowerCase() }}">
                {{ currentFlight.status }}
              </span>
            </div>
          </div>
          <div class="header-actions">
            <button class="btn btn-outline-secondary" (click)="goBack()">
              <i class="fas fa-arrow-left me-2"></i>Back to Flight Management
            </button>
          </div>
        </div>

        <!-- Loading State -->
        <div *ngIf="loading" class="loading-section">
          <div class="loading-spinner">
            <div class="spinner-border"></div>
            <p>Loading flight details...</p>
          </div>
        </div>

        <!-- Error / Status Alerts -->
        <div *ngIf="errorMessage && !loading" class="alert alert-danger">
          <i class="fas fa-exclamation-circle me-2"></i>
          <strong>Error:</strong> {{ errorMessage }}
          <button class="btn btn-outline-danger btn-sm ms-2" (click)="retryLoad()">
            <i class="fas fa-redo me-1"></i>Retry
          </button>
        </div>

        <div *ngIf="statusWillChange && !loading" class="alert alert-info">
          <i class="fas fa-info-circle me-2"></i>
          <strong>Status Update:</strong> The flight status will be automatically updated to
          <span class="badge bg-warning text-dark">{{ newStatusPreview }}</span>
          based on the new departure time.
        </div>

        <!-- Flight Edit Form -->
        <div class="form-card" *ngIf="!loading && !errorMessage && flightForm">
          <form [formGroup]="flightForm" (ngSubmit)="onSubmit()" class="flight-form">
            <!-- Flight Information Section -->
            <div class="form-section">
              <h3>Flight Information</h3>
              <div class="form-row">
                <div class="form-group">
                  <label for="flightNumber">Flight Number *</label>
                  <input
                    type="text"
                    id="flightNumber"
                    formControlName="flightNumber"
                    class="form-control"
                    [class.is-invalid]="flightNumber?.invalid && flightNumber?.touched">
                  <div *ngIf="flightNumber?.invalid && flightNumber?.touched" class="invalid-feedback">
                    <small *ngIf="flightNumber?.errors?.['required']">Flight number is required</small>
                    <small *ngIf="flightNumber?.errors?.['pattern']">Please enter a valid flight number</small>
                  </div>
                </div>

                <div class="form-group">
                  <label for="aircraftId">Aircraft *</label>
                  <select
                    id="aircraftId"
                    formControlName="aircraftId"
                    class="form-control"
                    [class.is-invalid]="aircraftId?.invalid && aircraftId?.touched">
                    <option value="">Select Aircraft</option>
                    <option *ngFor="let aircraft of availableAircraft" [value]="aircraft.aircraftId">
                      {{ aircraft.aircraftCode }} - {{ aircraft.manufacturer }} {{ aircraft.model }} ({{ aircraft.capacity }} seats)
                    </option>
                  </select>
                  <div *ngIf="aircraftId?.invalid && aircraftId?.touched" class="invalid-feedback">
                    <small>Please select an aircraft</small>
                  </div>
                </div>
              </div>
            </div>

            <!-- Route Selection Section -->
            <div class="form-section">
              <h3>Route Selection</h3>
              <div class="form-row">
                <div class="form-group" style="flex:1 1 60%">
                  <label for="routeId">Select Route *</label>
                  <select
                    id="routeId"
                    class="form-control"
                    (change)="onRouteSelect($any($event.target).value)"
                    [value]="selectedRouteId || ''"
                    [class.is-invalid]="!selectedRouteId && formSubmitted">
                    <option value="">-- Select a Route --</option>
                    <option *ngFor="let r of routes" [value]="r.routeId">
                      {{ r.routeCode }}: {{ r.originCity }} → {{ r.destinationCity }} ({{ r.distanceKm }} km)
                    </option>
                  </select>
                  <div *ngIf="!selectedRouteId && formSubmitted" class="invalid-feedback">
                    <small>Please select a route</small>
                  </div>
                </div>
                <div class="form-group" *ngIf="selectedRouteId" style="flex:1 1 40%">
                  <label>Route Details</label>
                  <div class="route-summary">
                    <strong>{{ selectedRoute?.routeCode }}</strong>
                    <div>{{ selectedRoute?.originCity }} → {{ selectedRoute?.destinationCity }}</div>
                    <small>{{ selectedRoute?.distanceKm }} km</small>
                  </div>
                </div>
              </div>
            </div>

            <!-- Schedule Information Section -->
            <div class="form-section">
              <h3>Schedule Information</h3>
              <div class="form-row">
                <div class="form-group">
                  <label for="departureTime">Departure Date & Time *</label>
                  <input
                    type="datetime-local"
                    id="departureTime"
                    formControlName="departureTime"
                    class="form-control"
                    [class.is-invalid]="departureTime?.invalid && departureTime?.touched">
                  <div *ngIf="departureTime?.invalid && departureTime?.touched" class="invalid-feedback">
                    <small>Please select departure date and time</small>
                  </div>
                </div>

                <div class="form-group">
                  <label for="arrivalTime">Arrival Date & Time *</label>
                  <input
                    type="datetime-local"
                    id="arrivalTime"
                    formControlName="arrivalTime"
                    class="form-control"
                    [class.is-invalid]="arrivalTime?.invalid && arrivalTime?.touched">
                  <div *ngIf="arrivalTime?.invalid && arrivalTime?.touched" class="invalid-feedback">
                    <small *ngIf="arrivalTime?.errors?.['required']">Please select arrival date and time</small>
                    <small *ngIf="arrivalTime?.errors?.['invalidTime']">Arrival time must be after departure time</small>
                  </div>
                </div>
              </div>
            </div>

            <!-- Pricing & Capacity Section -->
            <div class="form-section">
              <h3>Pricing & Capacity</h3>
              <div class="form-row">
                <div class="form-group">
                  <label for="basePrice">Base Price (INR) *</label>
                  <input
                    type="number"
                    id="basePrice"
                    formControlName="basePrice"
                    class="form-control"
                    min="1"
                    step="100"
                    [class.is-invalid]="basePrice?.invalid && basePrice?.touched">
                  <div *ngIf="basePrice?.invalid && basePrice?.touched" class="invalid-feedback">
                    <small>Base price is required</small>
                  </div>
                </div>
                <div class="form-group">
                  <label>Total Seats (Aircraft Capacity)</label>
                  <input
                    type="number"
                    class="form-control"
                    [value]="getAircraftCapacity()"
                    readonly
                    style="background:#f8f9fa; cursor:not-allowed;">
                  <small class="form-text text-muted">
                    Capacity fixed by selected aircraft (master data)
                  </small>
                </div>
              </div>
            </div>

            <!-- Fixed Seat Configuration (Read Only) -->
            <div class="form-section" *ngIf="selectedAircraft">
              <h3>Seat Configuration (Fixed)</h3>
              <div class="alert alert-info mb-3">
                <i class="fas fa-info-circle me-2"></i>
                Seat counts are defined by the aircraft master record and cannot be modified here. Adjust only pricing if required.
              </div>
              <div class="seat-classes-fixed">
                <div class="seat-class" *ngIf="selectedAircraft.economySeats">
                  <div class="sc-header"><strong>Economy</strong></div>
                  <div class="sc-body">
                    <label>Price per seat (INR)</label>
                    <input type="number" formControlName="economyPrice" class="form-control" min="1">
                  </div>
                </div>
                <div class="seat-class" *ngIf="selectedAircraft.businessSeats">
                  <div class="sc-header"><strong>Business</strong></div>
                  <div class="sc-body">
                    <label>Price per seat (INR)</label>
                    <input type="number" formControlName="businessPrice" class="form-control" min="0">
                  </div>
                </div>
                <div class="seat-class" *ngIf="selectedAircraft.firstClassSeats">
                  <div class="sc-header"><strong>First Class</strong></div>
                  <div class="sc-body">
                    <label>Price per seat (INR)</label>
                    <input type="number" formControlName="firstClassPrice" class="form-control" min="0">
                  </div>
                </div>
              </div>
            </div>

            <!-- Real-time Seat Availability (added) -->
            <div class="form-section" *ngIf="currentFlight && !loading && !errorMessage">
              <h3>Real-time Seat Availability</h3>
              <div class="alert alert-secondary mb-3">
                <div class="d-flex flex-wrap gap-4">
                  <div><strong>Economy:</strong> {{ currentFlight.availableEconomySeats }} / {{ currentFlight.economySeats }}</div>
                  <div><strong>Business:</strong> {{ currentFlight.availableBusinessSeats }} / {{ currentFlight.businessSeats }}</div>
                  <div><strong>First:</strong> {{ currentFlight.availableFirstClassSeats }} / {{ currentFlight.firstClassSeats }}</div>
                  <div><strong>Total Remaining:</strong> {{ (currentFlight.availableEconomySeats||0) + (currentFlight.availableBusinessSeats||0) + (currentFlight.availableFirstClassSeats||0) }}</div>
                </div>
                <small class="text-muted d-block mt-2">Values reflect current bookings. Seat class totals are locked to the selected aircraft configuration.</small>
              </div>
            </div>

            <!-- Form Actions -->
            <div class="form-actions">
              <button
                type="button"
                class="btn btn-outline-secondary"
                (click)="goBack()">
                <i class="fas fa-arrow-left me-2"></i>Cancel
              </button>
              <button
                type="submit"
                [disabled]="isSubmitting || !isFormReadyToSubmit()"
                class="btn btn-primary">
                <span *ngIf="isSubmitting" class="spinner-border spinner-border-sm me-2"></span>
                <i *ngIf="!isSubmitting" class="fas fa-save me-2"></i>
                {{ isSubmitting ? 'Updating Flight...' : 'Update Flight' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  `,
  styleUrl: './edit-flight.component.scss'
})
export class EditFlightComponent implements OnInit, OnDestroy {
  private destroy$ = new Subject<void>();

  flightForm!: FormGroup;
  loading = true;
  isSubmitting = false;
  formSubmitted = false;
  errorMessage = '';
  statusWillChange = false;
  newStatusPreview = '';

  flightId!: number;
  currentFlight?: Flight;
  availableAircraft: Aircraft[] = [];
  availableCrew: Crew[] = [];
  routes: Route[] = [];
  selectedRouteId: number | null = null;
  selectedAircraft: Aircraft | null = null; // track currently selected aircraft for read-only seats

  get selectedRoute(): Route | undefined {
    return this.routes.find(r => r.routeId === this.selectedRouteId!);
  }

  constructor(
    private fb: FormBuilder,
    private flightAdminService: FlightAdminService,
    private aircraftService: AircraftService,
    private crewService: CrewService,
    private notificationService: NotificationService,
    private router: Router,
    private route: ActivatedRoute,
    private routeService: RouteService
  ) {
    this.initializeForm();
  }

  ngOnInit(): void {
    this.route.params.pipe(takeUntil(this.destroy$)).subscribe(params => {
      this.flightId = +params['id'];
      if (this.flightId) {
        this.loadFlightData();
      } else {
        this.errorMessage = 'Invalid flight ID';
        this.loading = false;
      }
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  initializeForm(): void {
    this.flightForm = this.fb.group({
      flightNumber: ['', [Validators.required, Validators.pattern(/^[A-Z0-9]{2,6}$/)]],
      aircraftId: ['', Validators.required],
      departureTime: ['', Validators.required],
      arrivalTime: ['', Validators.required],
      basePrice: ['', [Validators.required, Validators.min(1)]],
      economyPrice: ['', [Validators.required, Validators.min(1)]],
      businessPrice: ['', [Validators.required, Validators.min(0)]],
      firstClassPrice: ['', [Validators.required, Validators.min(0)]]
    });

    // Setup only time-based validations
    this.flightForm.get('aircraftId')?.valueChanges.pipe(takeUntil(this.destroy$)).subscribe(id => this.onAircraftSelected(parseInt(id,10)));
    this.flightForm.get('departureTime')?.valueChanges.pipe(takeUntil(this.destroy$)).subscribe(() => { this.validateArrivalTime(); this.checkStatusUpdate(); });
    this.flightForm.get('arrivalTime')?.valueChanges.pipe(takeUntil(this.destroy$)).subscribe(() => this.validateArrivalTime());
  }

  checkStatusUpdate(): void {
    const departureTimeValue = this.flightForm.get('departureTime')?.value;
    if (!departureTimeValue || !this.currentFlight) {
      this.statusWillChange = false;
      return;
    }

    const newDepartureTime = new Date(departureTimeValue);
    const originalDepartureTime = new Date(this.currentFlight.departureTime);
    const now = new Date();

    console.log('=== STATUS UPDATE CHECK ===');
    console.log('Original departure:', originalDepartureTime);
    console.log('New departure:', newDepartureTime);
    console.log('Current time:', now);
    console.log('Current flight status:', this.currentFlight.status);

    // Calculate time difference in hours
    const timeDifferenceHours = Math.abs(newDepartureTime.getTime() - originalDepartureTime.getTime()) / (1000 * 60 * 60);
    console.log('Time difference (hours):', timeDifferenceHours);

    // More flexible status change detection:
    // 1. If departure time is moved to future by more than 1 hour from original time
    // 2. OR if departure time is moved to future from current time and differs from original
    const isDelayedByHours = timeDifferenceHours >= 1;
    const isDepartureInFuture = newDepartureTime > now;
    const isDepartureChanged = newDepartureTime.getTime() !== originalDepartureTime.getTime();

    console.log('Is delayed by hours:', isDelayedByHours);
    console.log('Is departure in future:', isDepartureInFuture);
    console.log('Is departure changed:', isDepartureChanged);

    // Update status to DELAYED if:
    // - Departure time changed by more than 1 hour from original AND is in future
    // - OR departure is moved to future and current status is SCHEDULED
    if ((isDelayedByHours && isDepartureInFuture) ||
        (isDepartureInFuture && isDepartureChanged && this.currentFlight.status === FlightStatus.SCHEDULED)) {
      this.statusWillChange = true;
      this.newStatusPreview = FlightStatus.DELAYED;
      console.log('✅ Status will change to DELAYED');
    } else {
      this.statusWillChange = false;
      console.log('❌ Status will not change');
    }
  }

  loadFlightData(): void {
    this.loading = true;
    this.errorMessage = '';

    // Use forkJoin for parallel loading to improve performance
    forkJoin({
      aircraft: this.aircraftService.getAllAircraft(0, 100).pipe(
        catchError(() => of({ success: false, data: { content: this.aircraftService.getAvailableAircraftForFlights() } }))
      ),
      routes: this.routeService.getAllRoutes().pipe(
        catchError(() => of([]))
      ),
      flight: this.flightAdminService.getFlightById(this.flightId).pipe(
        catchError(error => {
          console.error('Error loading flight:', error);
          throw error;
        })
      )
    }).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.loading = false)
    ).subscribe({
      next: ({ aircraft, routes, flight }) => {
        // Process aircraft data
        if (aircraft?.success && aircraft.data) {
          this.availableAircraft = aircraft.data.content || [];
        }

        // Process routes data
        this.routes = routes || [];

        // Process flight data
        if (flight?.success && flight.data) {
          this.currentFlight = flight.data;
          this.populateForm(this.currentFlight);
        } else {
          this.errorMessage = 'Flight not found';
        }
      },
      error: (error) => {
        console.error('Error loading flight data:', error);
        if (error.status === 403) {
          this.errorMessage = 'You do not have permission to edit this flight';
        } else if (error.status === 404) {
          this.errorMessage = 'Flight not found';
        } else {
          this.errorMessage = 'Failed to load flight data. Please try again.';
        }
      }
    });
  }

  populateForm(flight: Flight): void {
    // Find the route that matches this flight
    const matchingRoute = this.routes.find(r =>
      r.originCity === flight.originCity && r.destinationCity === flight.destinationCity
    );

    if (matchingRoute) {
      this.selectedRouteId = matchingRoute.routeId;
    }

    // Format datetime for input fields - FIXED: Use local time instead of UTC
    const formatForInput = (dateTime: string) => {
      if (!dateTime) return '';
      const date = new Date(dateTime);

      // Convert to local time for proper display in datetime-local input
      const localISOTime = new Date(date.getTime() - (date.getTimezoneOffset() * 60000))
        .toISOString()
        .slice(0, 16);

      console.log(`Formatting datetime: ${dateTime} -> ${localISOTime}`);
      return localISOTime;
    };

    // Calculate basePrice from economy price if not available
    const basePrice = flight.economyPrice || flight.basePrice || 0;

    console.log('=== POPULATING FORM WITH FLIGHT DATA ===');
    console.log('Flight pricing data:');
    console.log('- Economy Price:', flight.economyPrice);
    console.log('- Business Price:', flight.businessPrice);
    console.log('- First Class Price:', flight.firstClassPrice);
    console.log('- Base Price calculated:', basePrice);

    // set selectedAircraft for fixed seats
    this.selectedAircraft = this.availableAircraft.find(a => a.aircraftId === flight.aircraftId) || null;

    this.flightForm.patchValue({
      flightNumber: flight.flightNumber,
      aircraftId: flight.aircraftId,
      departureTime: formatForInput(flight.departureTime),
      arrivalTime: formatForInput(flight.arrivalTime),
      basePrice: basePrice,
      economyPrice: flight.economyPrice || basePrice,
      businessPrice: flight.businessPrice ?? (basePrice * 2),
      firstClassPrice: flight.firstClassPrice ?? (basePrice * 3)
    });

    console.log('Form values after patching:', this.flightForm.getRawValue());
  }

  onAircraftSelected(aircraftId: number): void {
    this.selectedAircraft = this.availableAircraft.find(a => a.aircraftId === aircraftId) || null;
  }

  onRouteSelect(value: string): void {
    this.selectedRouteId = value ? parseInt(value, 10) : null;
  }

  validateArrivalTime(): void {
    const departureTime = this.flightForm.get('departureTime')?.value;
    const arrivalTime = this.flightForm.get('arrivalTime')?.value;

    if (departureTime && arrivalTime) {
      const departure = new Date(departureTime);
      const arrival = new Date(arrivalTime);

      if (arrival <= departure) {
        this.flightForm.get('arrivalTime')?.setErrors({ invalidTime: true });
      } else {
        const arrivalControl = this.flightForm.get('arrivalTime');
        if (arrivalControl?.errors?.['invalidTime']) {
          delete arrivalControl.errors['invalidTime'];
          if (Object.keys(arrivalControl.errors).length === 0) {
            arrivalControl.setErrors(null);
          }
        }
      }
    }
  }

  onSubmit(): void {
    this.formSubmitted = true;

    if (!this.selectedRouteId) {
      this.notificationService.showError('Please select a route');
      return;
    }

    if (!this.flightForm.valid) {
      this.notificationService.showWarning('Please fill in all required fields correctly');
      return;
    }

    this.updateFlight();
  }

  updateFlight(): void {
    this.isSubmitting = true;

    const formValues = this.flightForm.getRawValue();
    const selectedRoute = this.routes.find(r => r.routeId === this.selectedRouteId!);
    if (!selectedRoute) { this.notificationService.showError('Invalid route selected'); this.isSubmitting = false; return; }

    // Seat counts derived strictly from aircraft master (or existing flight if aircraft unchanged / not found)
    const aircraft = this.availableAircraft.find(a => a.aircraftId == formValues.aircraftId) || null;
    const economySeats = aircraft?.economySeats ?? this.currentFlight?.economySeats ?? 0;
    const businessSeats = aircraft?.businessSeats ?? this.currentFlight?.businessSeats ?? 0;
    const firstClassSeats = aircraft?.firstClassSeats ?? this.currentFlight?.firstClassSeats ?? 0;
    const totalAvailableSeats = (aircraft?.capacity) ?? (economySeats + businessSeats + firstClassSeats);

    let newStatus = this.currentFlight?.status;
    if (this.statusWillChange) newStatus = FlightStatus.DELAYED;

    const updateData: UpdateFlightRequest = {
      flightId: this.flightId,
      flightNumber: formValues.flightNumber,
      origin: selectedRoute.originCity,
      destination: selectedRoute.destinationCity,
      departureTime: formValues.departureTime,
      arrivalTime: formValues.arrivalTime,
      aircraftId: parseInt(formValues.aircraftId,10),
      basePrice: parseFloat(formValues.basePrice),
      availableSeats: totalAvailableSeats,
      economySeats: economySeats,
      economyPrice: parseFloat(formValues.economyPrice),
      businessSeats: businessSeats,
      businessPrice: parseFloat(formValues.businessPrice),
      firstClassSeats: firstClassSeats,
      firstClassPrice: parseFloat(formValues.firstClassPrice),
      routeId: this.selectedRouteId ?? undefined,
      status: newStatus
    };

    this.flightAdminService.updateFlight(updateData).pipe(
      takeUntil(this.destroy$), finalize(() => this.isSubmitting = false)
    ).subscribe({
      next: (response) => {
        if (response.success) {
          this.notificationService.showSuccess('Flight updated successfully (seat configuration locked).');
          setTimeout(() => this.router.navigate(['/admin/flights/manage']), 1200);
        } else {
          this.notificationService.showError(response.message || 'Failed to update flight');
        }
      },
      error: () => {
        this.notificationService.showError('Error updating flight');
      }
    });
  }

  retryLoad(): void {
    this.errorMessage = '';
    this.loadFlightData();
  }

  goBack(): void {
    this.router.navigate(['/admin/flights/manage']);
  }

  // Utility methods
  getTotalConfiguredSeats(): number {
    // Updated: use selectedAircraft fixed seat counts instead of non-existent form controls
    if (!this.selectedAircraft) return 0;
    const economy = this.selectedAircraft.economySeats || 0;
    const business = this.selectedAircraft.businessSeats || 0;
    const firstClass = this.selectedAircraft.firstClassSeats || 0;
    return Number(economy) + Number(business) + Number(firstClass);
  }

  getAircraftCapacity(): number {
    const aircraftId = this.flightForm.get('aircraftId')?.value;
    const aircraft = this.availableAircraft.find(a => a.aircraftId == aircraftId);
    return aircraft ? aircraft.capacity || 0 : 0;
  }

  isSeatsConfigurationValid(): boolean {
    // Since seat config is locked/read-only from aircraft master, consider it valid if an aircraft is selected
    return !!this.selectedAircraft && this.getTotalConfiguredSeats() === this.getAircraftCapacity();
  }

  getCapacityUtilization(): number {
    const totalConfigured = this.getTotalConfiguredSeats();
    const aircraftCapacity = this.getAircraftCapacity();
    if (aircraftCapacity === 0) return 0;
    return Math.round((totalConfigured / aircraftCapacity) * 100);
  }

  isFormReadyToSubmit(): boolean {
    const hasFlightNumber = !!this.flightForm.get('flightNumber')?.value;
    const hasAircraft = !!this.flightForm.get('aircraftId')?.value;
    const hasRoute = !!this.selectedRouteId;
    const hasDeparture = !!this.flightForm.get('departureTime')?.value;
    const hasArrival = !!this.flightForm.get('arrivalTime')?.value;
    // Removed strict seat validation since seats are fixed by aircraft selection
    return hasFlightNumber && hasAircraft && hasRoute && hasDeparture && hasArrival;
  }

  // Form getters
  get flightNumber() { return this.flightForm.get('flightNumber'); }
  get aircraftId() { return this.flightForm.get('aircraftId'); }
  get departureTime() { return this.flightForm.get('departureTime'); }
  get arrivalTime() { return this.flightForm.get('arrivalTime'); }
  get basePrice() { return this.flightForm.get('basePrice'); }
  get economyPrice() { return this.flightForm.get('economyPrice'); }
  get businessPrice() { return this.flightForm.get('businessPrice'); }
  get firstClassPrice() { return this.flightForm.get('firstClassPrice'); }
}
