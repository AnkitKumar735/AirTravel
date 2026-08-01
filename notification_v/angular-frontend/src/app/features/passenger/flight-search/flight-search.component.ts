import { Component, OnInit, OnDestroy } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { CommonModule } from '@angular/common';
import { Location } from '@angular/common';
import { Subject, takeUntil } from 'rxjs';
import { interval, Subscription } from 'rxjs';
import { FlightSearchService } from '../../../core/services/flight-search.service';
import { NotificationService } from '../../../core/services/notification.service';
import { FlightSearchRequest, FlightSearchResult, TravelClass } from '../../../core/models/flight.model';
import { FlightStatusLabelPipe } from '../../../shared/pipes/flight-status-label.pipe';
import { FlightDurationPipe } from '../../../shared/pipes/flight-duration.pipe';
import { ClassOptionsArrayPipe } from '../../../shared/pipes/class-options-array.pipe';

@Component({
  selector: 'app-flight-search',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FlightStatusLabelPipe, FlightDurationPipe, ClassOptionsArrayPipe],
  template: `
    <div class="flight-search-container">
      <!-- Navigation Header without Back Button -->
      <div class="navigation-header" style="padding: 0.5rem 0;">
        <div class="container" style="max-width: 900px;">
          <div class="nav-content" style="gap: 0.5rem;">
            <div class="page-info">
              <h1 class="page-title" style="font-size: 1.5rem;">Search Flights</h1>
              <p class="page-subtitle" style="font-size: 1rem;">Find the perfect flight for your journey</p>
            </div>
            <div class="nav-actions">
              <button class="btn btn-outline-primary btn-sm" (click)="clearAllFilters()" type="button">
                <i class="fas fa-refresh me-2"></i>
                Reset
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Enhanced Search Form -->
      <div class="search-form-section">
        <div class="container">
          <div class="search-form-card">
            <div class="form-header">
              <h3><i class="fas fa-search me-2"></i>Flight Search</h3>
              <div class="form-actions">
                <button type="button" class="btn-swap" (click)="swapLocations()" title="Swap locations">
                  <i class="fas fa-exchange-alt"></i>
                </button>
              </div>
            </div>

            <form [formGroup]="searchForm" (ngSubmit)="onSearch()" class="flight-search-form">
              <div class="search-grid">
                <!-- Location Row -->
                <div class="location-row">
                  <div class="form-group">
                    <label for="origin">
                      <i class="fas fa-plane-departure me-2"></i>From
                    </label>
                    <div class="input-wrapper">
                      <select id="origin" formControlName="origin" class="form-control">
                        <option value="">Select departure city</option>
                        <option *ngFor="let city of cities" [value]="city">{{ city }}</option>
                      </select>
                      <div class="field-icon">
                        <i class="fas fa-map-marker-alt"></i>
                      </div>
                    </div>
                    <div class="validation-error" *ngIf="searchForm.get('origin')?.invalid && searchForm.get('origin')?.touched">
                      Please select departure city
                    </div>
                  </div>

                  <div class="form-group">
                    <label for="destination">
                      <i class="fas fa-plane-arrival me-2"></i>To
                    </label>
                    <div class="input-wrapper">
                      <select id="destination" formControlName="destination" class="form-control">
                        <option value="">Select destination city</option>
                        <option *ngFor="let city of cities" [value]="city">{{ city }}</option>
                      </select>
                      <div class="field-icon">
                        <i class="fas fa-map-marker-alt"></i>
                      </div>
                    </div>
                    <div class="validation-error" *ngIf="searchForm.get('destination')?.invalid && searchForm.get('destination')?.touched">
                      Please select destination city
                    </div>
                  </div>
                </div>

                <!-- Details Row -->
                <div class="details-row">
                  <div class="form-group">
                    <label for="departureDate">
                      <i class="fas fa-calendar me-2"></i>Departure Date
                    </label>
                    <div class="input-wrapper">
                      <input
                        type="date"
                        id="departureDate"
                        formControlName="departureDate"
                        class="form-control"
                        [min]="minDate">

                    </div>
                  </div>

                  <div class="form-group">
                    <label for="passengers">
                      <i class="fas fa-users me-2"></i>Passengers
                    </label>
                    <div class="input-wrapper">
                      <select id="passengers" formControlName="passengers" class="form-control">
                        <option *ngFor="let i of [1,2,3,4,5,6,7,8,9]" [value]="i">
                          {{ i }} {{ i === 1 ? 'Passenger' : 'Passengers' }}
                        </option>
                      </select>
                      <div class="field-icon">
                        <i class="fas fa-user-friends"></i>
                      </div>
                    </div>
                  </div>

                  <div class="form-group">
                    <label for="travelClass">
                      <i class="fas fa-crown me-2"></i>Travel Class
                    </label>
                    <div class="input-wrapper">
                      <select id="travelClass" formControlName="travelClass" class="form-control">
                        <option *ngFor="let travelClass of travelClasses" [value]="travelClass.value">
                          {{ travelClass.label }}
                        </option>
                      </select>
                      <div class="field-icon">
                        <i class="fas fa-star"></i>
                      </div>
                    </div>
                  </div>

                  <div class="search-button-group">
                    <button
                      type="submit"
                      [disabled]="!searchForm.valid || loading"
                      class="btn btn-primary btn-search">
                      <span *ngIf="loading" class="spinner-border spinner-border-sm me-2"></span>
                      <i *ngIf="!loading" class="fas fa-search me-2"></i>
                      {{ loading ? 'Searching...' : 'Search Flights' }}
                    </button>
                  </div>
                </div>
              </div>
            </form>
          </div>
        </div>
      </div>

      <!-- Enhanced Popular Destinations -->
      <div class="popular-destinations" *ngIf="popularDestinations.length > 0 && !searchPerformed">
        <div class="container">
          <div class="section-header">
            <h3><i class="fas fa-fire me-2"></i>Popular Destinations</h3>
            <p>Discover trending destinations with great flight deals</p>
          </div>
          <div class="destinations-grid">
            <div
              *ngFor="let destination of popularDestinations"
              class="destination-card"
              (click)="selectDestination(destination.city)">
              <div class="destination-image">
                <i class="fas fa-map-marker-alt"></i>
              </div>
              <div class="destination-info">
                <h4>{{ destination.city }}</h4>
                <p>{{ destination.flightCount }} flights available</p>
                <div class="destination-price">Starting from ₹5,999</div>
              </div>
              <div class="destination-arrow">
                <i class="fas fa-chevron-right"></i>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Enhanced Search Results -->
      <div class="search-results" *ngIf="searchPerformed">
        <div class="container">
          <div class="results-header">
            <div class="results-info">
              <h2><i class="fas fa-plane me-2"></i>Available Flights</h2>
              <div class="results-count">
                <span *ngIf="searchResults.length === 0 && !loading" class="no-results-text">
                  <i class="fas fa-exclamation-circle me-2"></i>
                  No flights found for your search criteria
                </span>
                <span *ngIf="searchResults.length > 0" class="results-found">
                  <i class="fas fa-check-circle me-2"></i>
                  {{ searchResults.length }} flights found
                </span>
              </div>
            </div>
            <div class="results-actions">
              <button class="btn btn-outline-secondary btn-sm" (click)="clearSearch()">
                <i class="fas fa-times me-2"></i>Clear Results
              </button>
            </div>
          </div>

          <!-- Enhanced Flight List -->
          <div class="flight-list">
            <div *ngFor="let flight of searchResults; trackBy: trackByFlightId" class="flight-card">
              <div class="flight-header">
                <div class="flight-info">
                  <h4 class="flight-number">
                    <i class="fas fa-plane me-2"></i>
                    {{ flight.flightNumber }}
                  </h4>
                  <p class="aircraft-info" *ngIf="flight.aircraft">
                    {{ flight.aircraft.manufacturer }} {{ flight.aircraft.model }}
                  </p>
                  <div class="flight-tags">
                    <span class="tag tag-direct">Direct Flight</span>
                  </div>
                </div>
                <div class="flight-status">
                  <span class="status-badge"
                        [ngClass]="{
                          'status-scheduled': flight.status === 'SCHEDULED',
                          'status-departed': flight.status === 'DEPARTED',
                          'status-cancelled': flight.status === 'CANCELLED',
                          'status-delayed': flight.status === 'DELAYED'
                        }">
                    <i class="fas me-1" [ngClass]="getStatusIcon(flight.status)"></i>
                    {{ flight.status | flightStatusLabel }}
                  </span>
                </div>
              </div>

              <div class="flight-body">
                <div class="route-timeline">
                  <div class="departure">
                    <div class="time">{{ flight.departureTime | date:'shortTime' }}</div>
                    <div class="city">{{ flight.origin }}</div>
                    <div class="date">{{ flight.departureTime | date:'EEE, MMM d' }}</div>
                  </div>

                  <div class="flight-path">
                    <div class="duration">
                      <i class="fas fa-clock me-1"></i>
                      {{ flight.duration || (flight.departureTime | flightDuration:flight.arrivalTime) }}
                    </div>
                    <div class="path-line">
                      <div class="airplane-icon">
                        <i class="fas fa-plane"></i>
                      </div>
                      <div class="path-dots">
                        <span></span><span></span><span></span>
                      </div>
                    </div>
                  </div>

                  <div class="arrival">
                    <div class="time">{{ flight.arrivalTime | date:'shortTime' }}</div>
                    <div class="city">{{ flight.destination }}</div>
                    <div class="date">{{ flight.arrivalTime | date:'EEE, MMM d' }}</div>
                  </div>
                </div>

                <div class="pricing-section">
                  <div class="selected-class">
                    <div class="class-badge">
                      <i class="fas fa-star me-1"></i>
                      {{ flight.selectedClassLabel || flight.selectedClass }}
                    </div>
                    <div class="price-info">
                      <div class="price">{{ flight.pricePerSeat | currency:'INR':'symbol':'1.0-0':'en-IN' }}</div>
                      <div class="total">Total: {{ flight.totalPrice | currency:'INR':'symbol':'1.0-0':'en-IN' }}</div>
                      <div class="seats">
                        <i class="fas fa-chair me-1"></i>
                        {{ flight.availableSeats }} seats available
                      </div>
                    </div>
                  </div>

                  <!-- Class Options -->
                  <div class="class-options" *ngIf="showClassOptions">
                    <div class="class-grid">
                      <div
                        *ngFor="let option of (flight.classOptions | classOptionsArray)"
                        class="class-option"
                        [ngClass]="[classModifier(option.name), isOptionSelected(flight, option) ? 'selected' : '']"
                        role="button"
                        tabindex="0"
                        (click)="selectClass(flight, option)"
                        (keydown.enter)="selectClass(flight, option)"
                        (keydown.space)="selectClass(flight, option); $event.preventDefault()"
                        [attr.aria-pressed]="isOptionSelected(flight, option)"
                        [attr.title]="option.name + ' - ' + (option.price | currency:'INR':'symbol':'1.0-0':'en-IN')">
                        <div class="class-name">{{ option.name }}</div>
                        <div class="class-price">{{ option.price | currency:'INR':'symbol':'1.0-0':'en-IN' }}</div>
                        <div class="class-seats">{{ option.available }} available</div>
                      </div>
                    </div>
                  </div>
                </div>

                <div class="booking-actions">
                  <button
                    *ngIf="flight.canBook"
                    (click)="bookFlight(flight)"
                    class="btn btn-primary btn-select">
                    <i class="fas fa-ticket-alt me-2"></i>
                    Select Flight
                  </button>
                  <button
                    *ngIf="!flight.canBook"
                    disabled
                    class="btn btn-secondary">
                    <i class="fas fa-ban me-2"></i>
                    Not Available
                  </button>
                  <button
                    (click)="toggleClassOptions()"
                    class="btn btn-outline-primary btn-sm">
                    <i class="fas fa-exchange-alt me-1"></i>
                    {{ showClassOptions ? 'Hide' : 'View' }} Classes
                  </button>
                </div>
              </div>
            </div>
          </div>

          <!-- Enhanced No Results -->
          <div *ngIf="searchResults.length === 0 && !loading && searchPerformed" class="no-results">
            <div class="no-results-content">
              <div class="no-results-icon">
                <i class="fas fa-search"></i>
              </div>
              <h3>No Flights Found</h3>
              <p>We couldn't find any flights matching your search criteria.</p>
              <div class="suggestions">
                <h4>Try these suggestions:</h4>
                <ul>
                  <li><i class="fas fa-calendar me-2"></i>Select different dates</li>
                  <li><i class="fas fa-map-marker-alt me-2"></i>Choose nearby airports</li>
                  <li><i class="fas fa-users me-2"></i>Reduce number of passengers</li>
                </ul>
              </div>
              <div class="no-results-actions">
                <button (click)="clearSearch()" class="btn btn-primary">
                  <i class="fas fa-redo me-2"></i>
                  New Search
                </button>
                <button (click)="goBack()" class="btn btn-outline-secondary">
                  <i class="fas fa-arrow-left me-2"></i>
                  Go Back
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Enhanced Loading State -->
      <div class="loading-section" *ngIf="loading">
        <div class="container">
          <div class="loading-content">
            <div class="loading-animation">
              <div class="plane-loader">
                <i class="fas fa-plane"></i>
              </div>
              <div class="loading-dots">
                <span></span><span></span><span></span>
              </div>
            </div>
            <h3>Searching for flights...</h3>
            <p>Finding the best options for your journey</p>
            <div class="loading-progress">
              <div class="progress-bar"></div>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  styleUrl: './flight-search.component.scss'
})
export class FlightSearchComponent implements OnInit, OnDestroy {
  searchForm: FormGroup;
  searchResults: FlightSearchResult[] = [];
  popularDestinations: {city: string, flightCount: number}[] = [];
  loading = false;
  searchPerformed = false;
  showClassOptions = false;

  // Cache dates to prevent infinite change detection
  private readonly currentDate = new Date();
  readonly minDate: string = this.currentDate.toISOString().split('T')[0];

  cities: string[] = [];
  travelClasses: {value: string, label: string, description: string}[] = [];
  private destroy$ = new Subject<void>();
  private focusListener = () => {
    if (this.searchPerformed && this.searchResults.length > 0) {
      this.refreshAvailabilities();
    }
  };
  private availabilityPollingSub?: Subscription;
  private readonly availabilityPollIntervalMs = 10000; // 10s polling for real-time seat updates

  constructor(
    private fb: FormBuilder,
    private flightSearchService: FlightSearchService,
    private notificationService: NotificationService,
    private router: Router,
    private route: ActivatedRoute,
    private location: Location
  ) {
    this.travelClasses = this.flightSearchService.getTravelClasses();

    // Initialize cities array directly to ensure all cities are available
    this.cities = [
      'Mumbai', 'Delhi', 'Bangalore', 'Chennai', 'Kolkata',
      'Hyderabad', 'Pune', 'Ahmedabad', 'Jaipur', 'Kochi',
      'Goa', 'Lucknow', 'Chandigarh', 'Indore', 'Nagpur',
      'Coimbatore', 'Vadodara', 'Visakhapatnam', 'Bhubaneswar',
      'Thiruvananthapuram', 'Srinagar', 'Amritsar', 'Dehradun',
      'Mangalore', 'Tiruchirappalli', 'Madurai', 'Vijayawada'
    ];

    this.searchForm = this.fb.group({
      origin: ['', Validators.required],
      destination: ['', Validators.required],
      departureDate: ['', Validators.required],
      passengers: [1, [Validators.required, Validators.min(1), Validators.max(9)]],
      travelClass: [TravelClass.ECONOMY, Validators.required]
    });

    // Set default departure date to tomorrow using cached date
    const tomorrow = new Date(this.currentDate);
    tomorrow.setDate(tomorrow.getDate() + 1);
    this.searchForm.patchValue({
      departureDate: tomorrow.toISOString().split('T')[0]
    });
  }

  ngOnInit(): void {
    this.initializeDateLimits();
    this.loadPopularDestinations();
    this.handleQueryParameters();
    window.addEventListener('focus', this.focusListener);
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
    window.removeEventListener('focus', this.focusListener);
    this.stopAvailabilityPolling();
  }

  private handleQueryParameters(): void {
    this.route.queryParams.pipe(takeUntil(this.destroy$)).subscribe(params => {
      if (params['destination']) {
        this.searchForm.patchValue({
          destination: params['destination']
        });
      }
      if (params['origin']) {
        this.searchForm.patchValue({
          origin: params['origin']
        });
      }
      if (params['departureDate']) {
        this.searchForm.patchValue({
          departureDate: params['departureDate']
        });
      }
      if (params['passengers']) {
        this.searchForm.patchValue({
          passengers: parseInt(params['passengers'])
        });
      }
      if (params['travelClass']) {
        this.searchForm.patchValue({
          travelClass: params['travelClass']
        });
      }
    });
  }

  private initializeDateLimits(): void {
    // Use cached date instead of creating new Date object
    // this.minDate is already set in the class properties using cached currentDate
  }

  loadPopularDestinations(): void {
    this.flightSearchService.getPopularDestinations().subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.popularDestinations = response.data.slice(0, 6);
        }
      },
      error: (error) => {
        console.error('Error loading popular destinations:', error);
      }
    });
  }

  private searchParams!: FlightSearchRequest;

  onSearch(): void {
    if (this.searchForm.valid) {
      this.loading = true;
      this.searchPerformed = true;

      this.searchParams = this.searchForm.value;

      this.flightSearchService.searchFlights(this.searchParams).subscribe({
        next: (response: any) => {
          console.log('Flight search response:', response);

          // Handle the response from the updated service
          if (response && response.flights) {
            // Use flights as returned by service; don't remap or we'll lose class-specific availability
            this.searchResults = response.flights.map((f: any) => {
              // Ensure totalPrice & canBook are consistent with current passengers count
              const passengers = this.searchParams.passengers;
              const totalPrice = (f.pricePerSeat ?? 0) * passengers;
              const canBook = (f.availableSeats ?? 0) >= passengers && (f.pricePerSeat ?? 0) > 0;
              return { ...f, totalPrice, canBook };
            });

            if (this.searchResults.length === 0) {
              this.notificationService.showInfo('No flights found for your search criteria. Try adjusting your search parameters.');
            } else {
              this.notificationService.showSuccess(`Found ${this.searchResults.length} flights for your search!`);
              // Trigger real-time availability refresh immediately after initial load
              this.refreshAvailabilities();
              this.startAvailabilityPolling();
            }
          } else {
            this.searchResults = [];
            this.notificationService.showInfo('No flights found for your search criteria');
            this.stopAvailabilityPolling();
          }

          this.loading = false;
          this.searchPerformed = true;
        },
        error: (error: any) => {
          console.error('Flight search error:', error);
          this.loading = false;
          this.searchResults = [];
          this.notificationService.showError('Error searching flights. Please try again.');
          this.stopAvailabilityPolling();
        }
      });
    } else {
      this.notificationService.showError('Please fill in all required fields correctly');
      this.markFormGroupTouched();
    }
  }

  private markFormGroupTouched(): void {
    Object.keys(this.searchForm.controls).forEach(key => {
      const control = this.searchForm.get(key);
      control?.markAsTouched();
    });
  }

  selectDestination(destination: string): void {
    this.searchForm.patchValue({ destination });
  }

  bookFlight(flight: any): void {
    // Navigate to booking page with flight details - ensure selected class travels forward
    this.router.navigate(['/passenger/book-flight'], {
      queryParams: {
        flightId: flight.flightId,
        passengers: this.searchForm.get('passengers')?.value,
        travelClass: flight.selectedClass // use the per-flight selected class (ECONOMY/BUSINESS/FIRST_CLASS)
      }
    });
    // After initiating booking, refresh availability for remaining list (optimistic follow-up)
    setTimeout(() => this.refreshAvailabilities(), 300);
  }

  clearSearch(): void {
    this.searchResults = [];
    this.searchForm.reset({
      passengers: 1,
      travelClass: TravelClass.ECONOMY,
      departureDate: this.minDate
    });
    this.stopAvailabilityPolling();
  }

  toggleClassOptions(): void {
    this.showClassOptions = !this.showClassOptions;
  }

  formatPrice(price: number): string {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR'
    }).format(price);
  }

  formatTime(dateTime: string): string {
    return new Date(dateTime).toLocaleTimeString('en-IN', {
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  formatDate(dateTime: string): string {
    return new Date(dateTime).toLocaleDateString('en-IN', {
      weekday: 'short',
      month: 'short',
      day: 'numeric'
    });
  }

  trackByFlightId(index: number, flight: FlightSearchResult): number {
    return flight.flightId;
  }

  goBack(): void {
    this.location.back();
  }

  swapLocations(): void {
    const origin = this.searchForm.get('origin')?.value;
    const destination = this.searchForm.get('destination')?.value;

    this.searchForm.patchValue({
      origin: destination,
      destination: origin
    });
  }

  clearAllFilters(): void {
    this.clearSearch();
    this.searchPerformed = false;
  }

  calculateDuration(departureTime: string, arrivalTime: string): string {
    if (!departureTime || !arrivalTime) return '';

    const departure = new Date(departureTime);
    const arrival = new Date(arrivalTime);
    const diffMs = arrival.getTime() - departure.getTime();
    const hours = Math.floor(diffMs / (1000 * 60 * 60));
    const minutes = Math.floor((diffMs % (1000 * 60 * 60)) / (1000 * 60));
    return `${hours}h ${minutes}m`;
  }

  getStatusLabel(status: string): string {
    const statusLabels: { [key: string]: string } = {
      SCHEDULED: 'Scheduled',
      DEPARTED: 'Departed',
      CANCELLED: 'Cancelled',
      DELAYED: 'Delayed'
    };
    return statusLabels[status] || status;
  }

  getStatusIcon(status?: string): string {
    switch (status) {
      case 'SCHEDULED': return 'fa-check-circle';
      case 'DEPARTED': return 'fa-plane-departure';
      case 'CANCELLED': return 'fa-times-circle';
      case 'DELAYED': return 'fa-exclamation-triangle';
      default: return 'fa-clock'; // fallback to prevent empty square box
    }
  }

  classModifier(name: string): string {
    if (!name) return 'class-option--unknown';
    return 'class-option--' + name.toLowerCase().trim().replace(/\s+/g, '-');
  }

  isOptionSelected(flight: any, option: any): boolean {
    if (!flight || !option) return false;
    const code = option.name.toUpperCase().replace(/\s+/g, '_');
    return flight.selectedClass === code;
  }

  selectClass(flight: any, option: any): void {
    if (!option) return;
    const code = option.name.toUpperCase().replace(/\s+/g, '_');
    if (code === flight.selectedClass) return; // already selected
    flight.selectedClass = code; // store code consistently
    flight.selectedClassLabel = option.name; // human friendly label
    flight.pricePerSeat = option.price;
    flight.availableSeats = option.available;
    const passengers = this.searchForm.get('passengers')?.value || 1;
    flight.totalPrice = option.price * passengers;
    flight.canBook = option.available >= passengers && option.price > 0;
  }

  private refreshAvailabilities(): void {
    if (!this.searchResults.length) return;
    this.flightSearchService.refreshFlightAvailabilities(this.searchResults, this.searchParams.passengers)
      .pipe(takeUntil(this.destroy$))
      .subscribe(updated => {
        // updated array is same references; trigger change detection by reassigning copy
        this.searchResults = [...updated];
      });
  }

  private startAvailabilityPolling(): void {
    this.stopAvailabilityPolling(); // ensure previous polling cleared
    this.availabilityPollingSub = interval(this.availabilityPollIntervalMs)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        if (this.searchPerformed && this.searchResults.length > 0) {
          this.refreshAvailabilities();
        }
      });
  }

  private stopAvailabilityPolling(): void {
    if (this.availabilityPollingSub) {
      this.availabilityPollingSub.unsubscribe();
      this.availabilityPollingSub = undefined;
    }
  }
}
