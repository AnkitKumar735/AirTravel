import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { FlightAdminService, CreateFlightRequest } from '../../../core/services/flight-admin.service';
import { AircraftService } from '../../../core/services/aircraft.service';
import { CrewService } from '../../../core/services/crew.service';
import { NotificationService } from '../../../core/services/notification.service';
import { Aircraft, Crew, Route } from '../../../core/models/common.model';
import { RouteService } from '../../../core/services/route.service';
import { of } from 'rxjs';
import { map, catchError } from 'rxjs/operators';

@Component({
  selector: 'app-create-flight',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="create-flight-container">
      <div class="container">
        <!-- Page Header -->
        <div class="page-header">
          <div class="header-content">
            <h1>Create New Flight</h1>
            <p>Add a new flight to the system with manufacturer-fixed seat configuration</p>
          </div>
          <div class="header-actions">
            <button class="btn btn-outline-secondary" (click)="goBack()">
              <i class="fas fa-arrow-left me-2"></i>Back to Flight Management
            </button>
          </div>
        </div>

        <!-- Flight Creation Form -->
        <div class="form-card">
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
                    placeholder="e.g., AI101"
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
                    (change)="onAircraftSelect()"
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
                    <option *ngFor="let r of routes" [value]="r.routeId">{{ r.routeCode }}: {{ r.originCity }} → {{ r.destinationCity }} ({{ r.distanceKm }} km)</option>
                  </select>
                  <div *ngIf="!selectedRouteId && formSubmitted" class="invalid-feedback">
                    <small>Please select a route</small>
                  </div>
                </div>
                <div class="form-group" *ngIf="selectedRouteId" style="flex:1 1 40%">
                  <label>Route Details</label>
                  <div class="route-summary">
                    <strong>{{ selectedRoute?.routeCode }}</strong>
                    <div>{{ selectedRoute?.originCity }} ({{ selectedRoute?.originAirport }}) → {{ selectedRoute?.destinationCity }} ({{ selectedRoute?.destinationAirport }})</div>
                    <small>{{ selectedRoute?.distanceKm }} km • ~{{ selectedRoute?.estimatedDurationMinutes }} min</small>
                  </div>
                </div>
              </div>
              <div *ngIf="routes.length === 0" class="alert alert-warning">
                <i class="fas fa-exclamation-triangle me-2"></i>
                <strong>No routes available!</strong> Please add routes first before creating flights.
                <button type="button" class="btn btn-outline-primary btn-sm ms-2" (click)="navigateToRoutes()">
                  <i class="fas fa-plus me-1"></i>Add Routes
                </button>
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
                    [min]="minDateTime"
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
                    [min]="minDateTime"
                    [class.is-invalid]="arrivalTime?.invalid && arrivalTime?.touched">
                  <div *ngIf="arrivalTime?.invalid && arrivalTime?.touched" class="invalid-feedback">
                    <small>Please select arrival date and time</small>
                  </div>
                </div>
              </div>
            </div>

            <!-- Additional Flight Details -->
            <div class="form-section">
              <h3>Additional Details</h3>
              <div class="form-row">
                <div class="form-group">
                  <label for="basePrice">Base Price (₹) *</label>
                  <input
                    type="number"
                    id="basePrice"
                    formControlName="basePrice"
                    class="form-control"
                    placeholder="Base fare"
                    min="0"
                    step="100"
                    [class.is-invalid]="basePrice?.invalid && basePrice?.touched">
                  <div *ngIf="basePrice?.invalid && basePrice?.touched" class="invalid-feedback">
                    <small>Please enter base price</small>
                  </div>
                  <small class="form-text text-muted">Base price used for calculations and minimum fare</small>
                </div>
              </div>
            </div>

            <!-- Crew Assignment Section -->
            <div class="form-section">
              <h3>Crew Assignment</h3>
              <div class="crew-assignment" [class.has-error]="formSubmitted && selectedCrew.length === 0">
                <div *ngIf="availableCrew.length > 0" class="crew-selection">
                  <div class="available-crew">
                    <h4>Available Crew Members <span class="text-danger">*</span></h4>
                    <div class="crew-list">
                      <div *ngFor="let crew of availableCrew" class="crew-item">
                        <label class="crew-checkbox">
                          <input
                            type="checkbox"
                            [value]="crew.crewId"
                            (change)="onCrewSelectionChange(crew, $event)"
                            [checked]="isCrewSelected(crew.crewId)">
                          <span class="crew-info">
                            <strong>{{ crew.name }}</strong>
                            <small>{{ crew.position }} ({{ crew.crewCode }})</small>
                          </span>
                        </label>
                      </div>
                    </div>
                  </div>

                  <div class="selected-crew" *ngIf="selectedCrew.length > 0">
                    <h4>Selected Crew ({{ selectedCrew.length }})</h4>
                    <div class="crew-summary">
                      <div *ngFor="let crew of selectedCrew" class="selected-crew-item">
                        <span>{{ crew.name }} - {{ crew.position }}</span>
                        <button type="button" class="btn btn-sm btn-outline-danger" (click)="removeCrewMember(crew)">
                          <i class="fas fa-times"></i>
                        </button>
                      </div>
                    </div>
                  </div>
                </div>

                <div *ngIf="availableCrew.length === 0" class="alert alert-warning">
                  <i class="fas fa-exclamation-triangle me-2"></i>
                  <strong>No crew members available.</strong> Please add crew members before creating a flight.
                </div>
                <div *ngIf="formSubmitted && selectedCrew.length === 0 && availableCrew.length > 0" class="validation-error mt-2">
                  <small class="text-danger"><i class="fas fa-exclamation-circle me-1"></i>Please select at least one crew member.</small>
                </div>
              </div>
            </div>

            <!-- Fixed Aircraft Seat Configuration (moved to bottom) -->
            <div class="form-section" *ngIf="selectedAircraft">
              <h3>Aircraft Seat Configuration (Fixed)</h3>
              <div class="alert alert-info mb-3">
                <i class="fas fa-info-circle me-2"></i>
                Seat layout is fixed by aircraft master data. Only adjust pricing; seat counts cannot be changed.
              </div>
              <div class="aircraft-config-display">
                <div class="aircraft-header">
                  <h4>{{ selectedAircraft.manufacturer }} {{ selectedAircraft.model }} ({{ selectedAircraft.aircraftCode }})</h4>
                  <p class="total-capacity">Total Capacity: {{ selectedAircraft.capacity }} seats</p>
                </div>
                <div class="seat-classes-grid">
                  <div class="seat-class-card" *ngIf="selectedAircraft.economySeats">
                    <div class="seat-icon"><i class="fas fa-chair"></i></div>
                    <div class="seat-info">
                      <h5>Economy Class</h5>
                      <p class="seat-count">{{ selectedAircraft.economySeats }} seats</p>
                      <div class="pricing-input">
                        <label>Price per seat (₹)</label>
                        <input type="number" formControlName="economyPrice" class="form-control" min="1">
                      </div>
                    </div>
                  </div>
                  <div class="seat-class-card" *ngIf="selectedAircraft.businessSeats">
                    <div class="seat-icon"><i class="fas fa-crown"></i></div>
                    <div class="seat-info">
                      <h5>Business Class</h5>
                      <p class="seat-count">{{ selectedAircraft.businessSeats }} seats</p>
                      <div class="pricing-input">
                        <label>Price per seat (₹)</label>
                        <input type="number" formControlName="businessPrice" class="form-control" min="1">
                      </div>
                    </div>
                  </div>
                  <div class="seat-class-card" *ngIf="selectedAircraft.firstClassSeats">
                    <div class="seat-icon"><i class="fas fa-gem"></i></div>
                    <div class="seat-info">
                      <h5>First Class</h5>
                      <p class="seat-count">{{ selectedAircraft.firstClassSeats }} seats</p>
                      <div class="pricing-input">
                        <label>Price per seat (₹)</label>
                        <input type="number" formControlName="firstClassPrice" class="form-control" min="1">
                      </div>
                    </div>
                  </div>
                </div>
                <!-- Added seat distribution visualization -->
                <div class="seat-distribution" *ngIf="selectedAircraft.capacity">
                  <div class="distribution-bar" [attr.data-total]="selectedAircraft.capacity">
                    <div class="segment economy" *ngIf="selectedAircraft.economySeats" [style.flex]="selectedAircraft.economySeats" [class.empty]="!selectedAircraft.economySeats">
                      <span *ngIf="getSeatPercent(selectedAircraft.economySeats) >= 8">{{ getSeatPercent(selectedAircraft.economySeats) }}%</span>
                    </div>
                    <div class="segment business" *ngIf="selectedAircraft.businessSeats" [style.flex]="selectedAircraft.businessSeats" [class.empty]="!selectedAircraft.businessSeats">
                      <span *ngIf="getSeatPercent(selectedAircraft.businessSeats) >= 8">{{ getSeatPercent(selectedAircraft.businessSeats) }}%</span>
                    </div>
                    <div class="segment first" *ngIf="selectedAircraft.firstClassSeats" [style.flex]="selectedAircraft.firstClassSeats" [class.empty]="!selectedAircraft.firstClassSeats">
                      <span *ngIf="getSeatPercent(selectedAircraft.firstClassSeats) >= 8">{{ getSeatPercent(selectedAircraft.firstClassSeats) }}%</span>
                    </div>
                  </div>
                  <ul class="distribution-legend">
                    <li *ngIf="selectedAircraft.economySeats"><span class="dot economy"></span>Economy: {{ selectedAircraft.economySeats }} ({{ getSeatPercent(selectedAircraft.economySeats) }}%)</li>
                    <li *ngIf="selectedAircraft.businessSeats"><span class="dot business"></span>Business: {{ selectedAircraft.businessSeats }} ({{ getSeatPercent(selectedAircraft.businessSeats) }}%)</li>
                    <li *ngIf="selectedAircraft.firstClassSeats"><span class="dot first"></span>First: {{ selectedAircraft.firstClassSeats }} ({{ getSeatPercent(selectedAircraft.firstClassSeats) }}%)</li>
                  </ul>
                </div>
              </div>
            </div>

            <!-- Form Actions -->
            <div class="form-actions">
              <button
                type="button"
                class="btn btn-outline-secondary"
                (click)="resetForm()">
                <i class="fas fa-undo me-2"></i>Reset Form
              </button>
              <button
                type="submit"
                [disabled]="isSubmitting || !isFormReadyToSubmit()"
                class="btn btn-success">
                <span *ngIf="isSubmitting" class="spinner-border spinner-border-sm me-2"></span>
                <i *ngIf="!isSubmitting" class="fas fa-plus me-2"></i>
                {{ isSubmitting ? 'Creating Flight...' : 'Create Flight' }}
              </button>
            </div>
          </form>
        </div>

        <!-- Form Preview -->
        <div class="preview-card" *ngIf="flightForm.valid && selectedRouteId && selectedAircraft">
          <h3>Flight Preview</h3>
          <div class="preview-content">
            <div class="preview-row">
              <span class="label">Flight:</span>
              <span class="value">{{ flightForm.get('flightNumber')?.value }}</span>
            </div>
            <div class="preview-row">
              <span class="label">Aircraft:</span>
              <span class="value">{{ selectedAircraft.manufacturer }} {{ selectedAircraft.model }} ({{ selectedAircraft.aircraftCode }})</span>
            </div>
            <div class="preview-row">
              <span class="label">Route:</span>
              <span class="value">{{ selectedRoute?.originCity }} → {{ selectedRoute?.destinationCity }}</span>
            </div>
            <div class="preview-row">
              <span class="label">Total Seats:</span>
              <span class="value">{{ selectedAircraft.capacity }} (E:{{ selectedAircraft.economySeats }} B:{{ selectedAircraft.businessSeats }} F:{{ selectedAircraft.firstClassSeats }})</span>
            </div>
            <div class="preview-row">
              <span class="label">Departure:</span>
              <span class="value">{{ formatDateTime(flightForm.get('departureTime')?.value) }}</span>
            </div>
            <div class="preview-row">
              <span class="label">Arrival:</span>
              <span class="value">{{ formatDateTime(flightForm.get('arrivalTime')?.value) }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  styleUrl: './create-flight.component.scss'
})
export class CreateFlightComponent implements OnInit {
  flightForm: FormGroup;
  isSubmitting = false;
  formSubmitted = false;
  availableAircraft: Aircraft[] = [];
  availableCrew: Crew[] = [];
  selectedCrew: Crew[] = [];
  selectedAircraft: Aircraft | null = null;
  minDateTime: string;
  routes: Route[] = [];
  selectedRouteId: number | null = null;
  get selectedRoute(): Route | undefined { return this.routes.find(r => r.routeId === this.selectedRouteId!); }

  constructor(
    private fb: FormBuilder,
    private flightAdminService: FlightAdminService,
    private aircraftService: AircraftService,
    private crewService: CrewService,
    private routeService: RouteService,
    private notificationService: NotificationService,
    private router: Router
  ) {
    this.flightForm = this.createFlightForm();
    const now = new Date();
    now.setMinutes(now.getMinutes() + 5);
    this.minDateTime = now.toISOString().slice(0, 16);
  }

  ngOnInit(): void {
    this.loadDropdownData();
  }

  onAircraftSelect(): void {
    const aircraftId = this.flightForm.get('aircraftId')?.value;
    this.selectedAircraft = this.availableAircraft.find(a => a.aircraftId == aircraftId) || null;
    this.applySeatPriceValidators();
  }

  private applySeatPriceValidators(): void {
    const econ = this.flightForm.get('economyPrice');
    const bus = this.flightForm.get('businessPrice');
    const first = this.flightForm.get('firstClassPrice');
    const aircraft = this.selectedAircraft; // local ref for narrowing
    if (!aircraft) {
      [econ, bus, first].forEach(c => { c?.disable({ emitEvent: false }); });
      return;
    }
    const econSeats = aircraft.economySeats ?? 0;
    const busSeats = aircraft.businessSeats ?? 0;
    const firstSeats = aircraft.firstClassSeats ?? 0;

    if (econSeats > 0) {
      econ?.setValidators([Validators.required, Validators.min(1)]); econ?.enable({ emitEvent: false });
    } else { econ?.clearValidators(); econ?.reset(); econ?.disable({ emitEvent: false }); }

    if (busSeats > 0) {
      bus?.setValidators([Validators.required, Validators.min(1)]); bus?.enable({ emitEvent: false });
    } else { bus?.clearValidators(); bus?.reset(); bus?.disable({ emitEvent: false }); }

    if (firstSeats > 0) {
      first?.setValidators([Validators.required, Validators.min(1)]); first?.enable({ emitEvent: false });
    } else { first?.clearValidators(); first?.reset(); first?.disable({ emitEvent: false }); }

    [econ, bus, first].forEach(c => { c?.updateValueAndValidity({ emitEvent: false }); });
  }

  createFlightForm(): FormGroup {
    return this.fb.group({
      flightNumber: ['', [Validators.required, Validators.pattern(/^[A-Z0-9]{2,6}$/)]],
      aircraftId: ['', Validators.required],
      departureTime: ['', Validators.required],
      arrivalTime: ['', Validators.required],
      basePrice: ['', [Validators.required, Validators.min(1)]],
      economyPrice: ['', [Validators.required, Validators.min(1)]],
      businessPrice: ['', [Validators.min(1)]],
      firstClassPrice: ['', [Validators.min(1)]]
    });
  }

  loadDropdownData(): void {
    // Load aircraft
    this.aircraftService.getAllAircraft().subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.availableAircraft = response.data.content?.filter(a => a.status === 'ACTIVE') || [];
        }
      },
      error: (error) => console.error('Error loading aircraft:', error)
    });

    // Load routes - routes service returns Route[] directly, not wrapped in ApiResponse
    this.routeService.getAllRoutes().subscribe({
      next: (routes) => {
        this.routes = routes || [];
      },
      error: (error) => console.error('Error loading routes:', error)
    });

    // Load crew
    this.crewService.getAllCrew().subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.availableCrew = (response.data.content || []).filter(c => c.status === 'AVAILABLE');
        }
      },
      error: (error) => console.error('Error loading crew:', error)
    });
  }

  onRouteSelect(routeId: string): void {
    this.selectedRouteId = routeId ? parseInt(routeId) : null;
  }

  onCrewSelectionChange(crew: Crew, event: any): void {
    if (event.target.checked) {
      this.selectedCrew.push(crew);
    } else {
      this.selectedCrew = this.selectedCrew.filter(c => c.crewId !== crew.crewId);
    }
  }

  isCrewSelected(crewId: number): boolean {
    return this.selectedCrew.some(c => c.crewId === crewId);
  }

  removeCrewMember(crew: Crew): void {
    this.selectedCrew = this.selectedCrew.filter(c => c.crewId !== crew.crewId);
  }

  isFormReadyToSubmit(): boolean {
    return this.flightForm.valid && !!this.selectedRouteId && !!this.selectedAircraft && this.selectedCrew.length > 0 && this.availableCrew.length > 0;
  }

  onSubmit(): void {
    this.formSubmitted = true;

    // Crew selection mandatory check (generic guard)
    if (this.selectedCrew.length === 0) {
      if (this.availableCrew.length === 0) {
        this.notificationService.showError('Cannot create flight: no crew available. Please add crew first.');
      } else {
        this.notificationService.showError('Please select at least one crew member.');
      }
      return;
    }

    if (this.isFormReadyToSubmit() && !this.isSubmitting) {
      this.isSubmitting = true;

      // Get route details for origin and destination
      const route = this.selectedRoute;
      if (!route) {
        this.isSubmitting = false;
        this.notificationService.showError('Please select a valid route');
        return;
      }

      const flightData: CreateFlightRequest = {
        flightNumber: this.flightForm.value.flightNumber,
        origin: route.originCity,
        destination: route.destinationCity,
        aircraftId: parseInt(this.flightForm.value.aircraftId),
        routeId: this.selectedRouteId!,
        departureTime: this.flightForm.value.departureTime,
        arrivalTime: this.flightForm.value.arrivalTime,
        basePrice: this.flightForm.value.basePrice,
        availableSeats: this.selectedAircraft!.capacity || 0,
        economySeats: this.selectedAircraft!.economySeats || 0,
        businessSeats: this.selectedAircraft!.businessSeats || 0,
        firstClassSeats: this.selectedAircraft!.firstClassSeats || 0,
        economyPrice: this.flightForm.value.economyPrice,
        businessPrice: this.flightForm.value.businessPrice,
        firstClassPrice: this.flightForm.value.firstClassPrice,
        assignedCrewIds: this.selectedCrew.map(c => c.crewId)
      };

      this.flightAdminService.createFlight(flightData).subscribe({
        next: (response) => {
          this.isSubmitting = false;
          if (response.success) {
            this.notificationService.showSuccess('Flight created successfully with fixed seat configuration!');
            this.router.navigate(['/admin/flights']);
          } else {
            this.notificationService.showError(response.message || 'Failed to create flight');
          }
        },
        error: (error) => {
          this.isSubmitting = false;
          console.error('Error creating flight:', error);
          this.notificationService.showError('Error creating flight. Please try again.');
        }
      });
    }
  }

  resetForm(): void {
    this.flightForm.reset();
    this.formSubmitted = false;
    this.selectedRouteId = null;
    this.selectedAircraft = null;
    this.selectedCrew = [];
    this.notificationService.showInfo('Form has been reset');
  }

  goBack(): void {
    this.router.navigate(['/admin/flights']);
  }

  navigateToRoutes(): void {
    this.router.navigate(['/admin/routes']);
  }

  formatDateTime(dateTimeStr: string): string {
    if (!dateTimeStr) return '';
    return new Date(dateTimeStr).toLocaleString();
  }

  // Form getters
  get flightNumber() { return this.flightForm.get('flightNumber'); }
  get aircraftId() { return this.flightForm.get('aircraftId'); }
  get departureTime() { return this.flightForm.get('departureTime'); }
  get arrivalTime() { return this.flightForm.get('arrivalTime'); }
  get basePrice() { return this.flightForm.get('basePrice'); }

  // Seat distribution helper
  getSeatPercent(count: number | undefined | null): number {
    if (!this.selectedAircraft || !count || this.selectedAircraft.capacity === 0) return 0;
    return Math.round((count / this.selectedAircraft.capacity) * 100);
  }
}
