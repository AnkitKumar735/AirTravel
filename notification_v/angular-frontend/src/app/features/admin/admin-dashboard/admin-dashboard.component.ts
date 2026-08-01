import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { FlightAdminService } from '../../../core/services/flight-admin.service';
import { AircraftService } from '../../../core/services/aircraft.service';
import { CrewService } from '../../../core/services/crew.service';
import { RouteService } from '../../../core/services/route.service';
import { NotificationService } from '../../../core/services/notification.service';
import { User } from '../../../core/models/user.model';
import { Flight, FlightStatus } from '../../../core/models/flight.model';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="admin-dashboard">
      <div class="container">
        <!-- Dashboard Header -->
        <div class="dashboard-header">
          <div class="welcome-section">
            <h1>Admin Dashboard</h1>
            <p *ngIf="currentUser">Welcome back, {{ currentUser.firstName }}! Manage your air travel operations.</p>
          </div>
          <div class="header-actions">
            <button class="btn btn-outline-primary" (click)="refreshDashboard()">
              <i class="fas fa-sync me-2"></i>Refresh Data
            </button>
          </div>
        </div>

        <!-- Loading State -->
        <div *ngIf="loading" class="loading-section">
          <div class="loading-spinner">
            <div class="spinner-border"></div>
            <p>Loading dashboard data...</p>
          </div>
        </div>

        <!-- Error State -->
        <div *ngIf="errorMessage && !loading" class="error-section">
          <div class="alert alert-warning">
            <i class="fas fa-exclamation-triangle me-2"></i>
            {{ errorMessage }}
          </div>
        </div>

        <!-- Metrics Grid -->
        <div class="metrics-grid" *ngIf="!loading">
          <!-- Flight Metrics -->
          <div class="metric-card primary"
               (click)="navigateToFlightManagement()"
               tabindex="0"
               role="button">
            <div class="metric-header">
              <h3>Flights</h3>
              <i class="fas fa-plane metric-icon"></i>
            </div>
            <div class="metric-body">
              <div class="metric-value">{{ flightMetrics.totalFlights }}</div>
              <div class="metric-label">Total Flights</div>
              <div class="metric-details">
                <span class="detail-item">
                  <i class="fas fa-clock text-warning"></i>
                  {{ flightMetrics.scheduledFlights }} Scheduled
                </span>
                <span class="detail-item">
                  <i class="fas fa-check-circle text-success"></i>
                  {{ flightMetrics.activeFlights }} Active
                </span>
              </div>
            </div>
          </div>

          <!-- Aircraft Metrics -->
          <div class="metric-card success"
               (click)="navigateToAircraftManagement()"
               tabindex="0"
               role="button">
            <div class="metric-header">
              <h3>Aircraft</h3>
              <i class="fas fa-plane-departure metric-icon"></i>
            </div>
            <div class="metric-body">
              <div class="metric-value">{{ resourceMetrics.totalAircraft }}</div>
              <div class="metric-label">Total Aircraft</div>
              <div class="metric-details">
                <span class="detail-item">
                  <i class="fas fa-check-circle text-success"></i>
                  {{ resourceMetrics.activeAircraft }} Active
                </span>
                <span class="detail-item">
                  <i class="fas fa-tools text-warning"></i>
                  {{ resourceMetrics.maintenanceAircraft || 0 }} Maintenance
                </span>
              </div>
            </div>
          </div>

          <!-- Crew Metrics -->
          <div class="metric-card info"
               (click)="navigateToCrewManagement()"
               tabindex="0"
               role="button">
            <div class="metric-header">
              <h3>Crew</h3>
              <i class="fas fa-users metric-icon"></i>
            </div>
            <div class="metric-body">
              <div class="metric-value">{{ resourceMetrics.totalCrew }}</div>
              <div class="metric-label">Total Crew</div>
              <div class="metric-details">
                <span class="detail-item">
                  <i class="fas fa-user-check text-success"></i>
                  {{ resourceMetrics.availableCrew }} Available
                </span>
                <span class="detail-item">
                  <i class="fas fa-user-clock text-info"></i>
                  {{ resourceMetrics.onDutyCrew || 0 }} On Duty
                </span>
              </div>
            </div>
          </div>

          <!-- Route Metrics -->
          <div class="metric-card info"
               (click)="navigateToRouteManagement()"
               tabindex="0"
               role="button">
            <div class="metric-header">
              <h3>Routes</h3>
              <i class="fas fa-route metric-icon"></i>
            </div>
            <div class="metric-body">
              <div class="metric-value">{{ routeMetrics.totalRoutes }}</div>
              <div class="metric-label">Total Routes</div>
              <div class="metric-details">
                <span class="detail-item">
                  <i class="fas fa-map-marker-alt text-success"></i>
                  {{ routeMetrics.activeCities }} Active Cities
                </span>
              </div>
            </div>
          </div>

          <!-- System Status -->
          <div class="metric-card warning">
            <div class="metric-header">
              <h3>System</h3>
              <i class="fas fa-server metric-icon"></i>
            </div>
            <div class="metric-body">
              <div class="metric-value status-{{ systemStatus.status.toLowerCase() }}">
                {{ systemStatus.status }}
              </div>
              <div class="metric-label">System Status</div>
              <div class="metric-details">
                <span class="detail-item">
                  <i class="fas fa-cog text-primary"></i>
                  {{ systemStatus.activeServices }} Services Active
                </span>
              </div>
            </div>
          </div>
        </div>

        <!-- Recent Flights (Improved Presentation) -->
        <div class="recent-flights-section" *ngIf="!loading && recentFlights.length > 0">
          <div class="section-header">
            <h2>Recent Flights</h2>
            <button class="btn btn-link" (click)="navigateToFlightManagement()">View All</button>
          </div>
          <div class="flights-grid">
            <div class="flight-card status-{{ flight.status.toLowerCase() }}" *ngFor="let flight of recentFlights; trackBy: trackByFlightId">
              <div class="flight-card-header">
                <div class="flight-id">
                  <i class="fas fa-plane"></i>
                  <span>{{ flight.flightNumber }}</span>
                </div>
                <span class="status-badge status-{{ flight.status.toLowerCase() }}">{{ flight.status }}</span>
              </div>
              <div class="route-line">
                <span class="city origin">{{ flight.originCity }}</span>
                <i class="fas fa-arrow-right"></i>
                <span class="city dest">{{ flight.destinationCity }}</span>
              </div>
              <div class="time-row">
                <div class="time-block">
                  <label>Departure</label>
                  <div class="value">{{ formatDateTime(flight.departureTime) }}</div>
                </div>
                <div class="time-block" *ngIf="flight.arrivalTime">
                  <label>Arrival</label>
                  <div class="value">{{ formatDateTime(flight.arrivalTime) }}</div>
                </div>
              </div>
              <div class="meta-row">
                <span class="relative" *ngIf="flight.departureTime && (flight.status==='SCHEDULED' || flight.status==='DELAYED')">{{ getRelativeTime(flight.departureTime) }}</span>
                <a class="btn btn-xs btn-outline-primary manage-btn"
                   [routerLink]="['/admin/flights/edit', flight.flightId]"
                   (click)="manualNavigate(flight.flightId, $event)">
                  Manage<span class="dbg-id" *ngIf="debugIds">#{{flight.flightId}}</span>
                </a>
              </div>
            </div>
          </div>
        </div>

        <!-- No Data State -->
        <div *ngIf="!loading && isEmptyDashboard()" class="empty-state">
          <i class="fas fa-chart-line"></i>
          <h3>Welcome to Admin Dashboard</h3>
          <p>Start by managing your aircraft, crew, and routes to create flights.</p>
          <div class="empty-state-actions">
            <button class="btn btn-primary me-2" (click)="navigateToAircraftManagement()">
              <i class="fas fa-plane me-2"></i>Manage Aircraft
            </button>
            <button class="btn btn-success" (click)="navigateToCrewManagement()">
              <i class="fas fa-users me-2"></i>Manage Crew
            </button>
          </div>
        </div>
      </div>
    </div>
  `,
  styleUrl: './admin-dashboard.component.scss'
})
export class AdminDashboardComponent implements OnInit {
  currentUser: User | null = null;
  loading = false;
  errorMessage = '';

  // Metrics - all dynamic, no hardcoded data
  flightMetrics = {
    totalFlights: 0,
    activeFlights: 0,
    scheduledFlights: 0,
    todayFlights: 0
  };

  resourceMetrics = {
    totalAircraft: 0,
    activeAircraft: 0,
    maintenanceAircraft: 0,
    totalCrew: 0,
    availableCrew: 0,
    onDutyCrew: 0
  };

  routeMetrics = {
    totalRoutes: 0,
    activeCities: 0
  };

  systemStatus = {
    status: 'Online',
    activeServices: 4
  };

  // Recent flights data - dynamic
  recentFlights: Flight[] = [];

  debugIds = false; // toggle to true if you want to see flight ids on buttons

  constructor(
    private authService: AuthService,
    private flightAdminService: FlightAdminService,
    private aircraftService: AircraftService,
    private crewService: CrewService,
    private routeService: RouteService,
    private notificationService: NotificationService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadUserData();
    this.loadDashboardMetrics();
  }

  loadUserData(): void {
    this.authService.currentUser$.subscribe({
      next: (user) => {
        this.currentUser = user;
        if (!user) {
          this.router.navigate(['/auth/login']);
        }
      },
      error: (error) => {
        console.error('Error loading user data:', error);
        this.logout();
      }
    });
  }

  loadDashboardMetrics(): void {
    this.loading = true;
    this.errorMessage = '';

    // Load aircraft statistics - backend only
    this.aircraftService.getAircraftStatistics().subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.resourceMetrics.totalAircraft = response.data.totalAircraft || 0;
          this.resourceMetrics.activeAircraft = response.data.activeAircraft || 0;
          this.resourceMetrics.maintenanceAircraft = response.data.maintenanceAircraft || 0;
        } else {
          this.resourceMetrics.totalAircraft = 0;
          this.resourceMetrics.activeAircraft = 0;
          this.resourceMetrics.maintenanceAircraft = 0;
        }
      },
      error: (error) => {
        console.error('Error loading aircraft statistics:', error);
        this.resourceMetrics.totalAircraft = 0;
        this.resourceMetrics.activeAircraft = 0;
        this.resourceMetrics.maintenanceAircraft = 0;
      }
    });

    // Load flight statistics
    this.flightAdminService.getFlightStatistics().subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.flightMetrics = {
            totalFlights: response.data.totalFlights || 0,
            activeFlights: response.data.activeFlights || 0,
            scheduledFlights: response.data.scheduledFlights || 0,
            todayFlights: response.data.todayFlights || 0
          };
        }
      },
      error: (error) => {
        console.error('Error loading flight statistics:', error);
      }
    });

    // Load recent flights
    this.flightAdminService.getRecentFlights(5).subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.recentFlights = response.data
            .slice() // copy
            .sort((a: any, b: any) => new Date(b.departureTime).getTime() - new Date(a.departureTime).getTime());
        }
      },
      error: (error) => {
        console.error('Error loading recent flights:', error);
      }
    });

    // Load crew statistics
    this.crewService.getCrewStatistics().subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.resourceMetrics.totalCrew = response.data.totalCrew || 0;
          this.resourceMetrics.availableCrew = response.data.availableCrew || 0;
          // Use onDutyCrew if provided else fallback to assignedCrew
          this.resourceMetrics.onDutyCrew = (response.data.onDutyCrew ?? response.data.assignedCrew) || 0;
        }
      },
      error: (error) => {
        console.error('Error loading crew statistics:', error);
      }
    });

    // Load route statistics
    this.routeService.getAllRoutes().subscribe({
      next: (routes) => {
        this.routeMetrics.totalRoutes = routes.length;
        const cities = new Set();
        routes.forEach(r => {
          cities.add(r.originCity);
          cities.add(r.destinationCity);
        });
        this.routeMetrics.activeCities = cities.size;
        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading route statistics:', error);
        this.loading = false;
      }
    });
  }

  // Emergency data recovery for dashboard
  emergencyDataRecovery(): void {
    this.loading = true;
    this.errorMessage = '';
    this.notificationService.showInfo('Attempting emergency data recovery...');

    this.aircraftService.recoverAircraftData().subscribe({
      next: (recoveredAircraft) => {
        console.log('[Dashboard] Data recovery completed:', recoveredAircraft.length);
        if (recoveredAircraft.length > 0) {
          // Update metrics immediately
          this.resourceMetrics.totalAircraft = recoveredAircraft.length;
          this.resourceMetrics.activeAircraft = recoveredAircraft.filter(a => a.status === 'ACTIVE').length;
          this.resourceMetrics.maintenanceAircraft = recoveredAircraft.filter(a => a.status === 'MAINTENANCE').length;

          this.notificationService.showSuccess(`Successfully recovered ${recoveredAircraft.length} aircraft!`);
          this.errorMessage = '';
        } else {
          this.notificationService.showError('No aircraft data could be recovered.');
        }
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        console.error('Emergency recovery failed:', error);
        this.notificationService.showError('Emergency recovery failed. Please check your backend connection.');
      }
    });
  }

  refreshDashboard(): void {
    this.loadDashboardMetrics();
    this.notificationService.showSuccess('Dashboard data refreshed successfully');
  }

  // Navigation methods
  navigateToCreateFlight(): void {
    this.router.navigate(['/admin/flights/create']);
  }

  navigateToFlightManagement(): void {
    this.router.navigate(['/admin/flights/manage']);
  }

  navigateToAircraftManagement(): void {
    this.router.navigate(['/admin/aircraft/manage']);
  }

  navigateToCrewManagement(): void {
    this.router.navigate(['/admin/crew/manage']);
  }

  navigateToRouteManagement(): void {
    this.router.navigate(['/admin/routes/manage']);
  }

  manageFlight(flightId: number, event?: Event): void {
    if (event) { event.stopPropagation(); }
    if (flightId == null) {
      console.warn('manageFlight called with invalid flightId', flightId);
      this.notificationService.showError('Unable to open flight – missing ID');
      return;
    }
    this.router.navigate(['/admin/flights/edit', flightId]);
  }

  // Utility methods
  formatDateTime(dateTime: string): string {
    if (!dateTime) return 'N/A';

    const date = new Date(dateTime);
    return date.toLocaleDateString() + ' ' + date.toLocaleTimeString([], {
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  getRelativeTime(dateTime: string): string {
    if (!dateTime) return '';
    const now = Date.now();
    const t = new Date(dateTime).getTime();
    const diffMs = t - now; // future positive
    const abs = Math.abs(diffMs);
    const mins = Math.round(abs / 60000);
    const hours = Math.round(abs / 3600000);
    const days = Math.round(abs / 86400000);
    const suffix = diffMs >= 0 ? 'from now' : 'ago';
    if (mins < 60) return `${mins}m ${suffix}`;
    if (hours < 24) return `${hours}h ${suffix}`;
    return `${days}d ${suffix}`;
  }

  trackByFlightId(index: number, flight: Flight): number { return flight.flightId; }

  isEmptyDashboard(): boolean {
    return this.flightMetrics.totalFlights === 0 &&
           this.resourceMetrics.totalAircraft === 0 &&
           this.resourceMetrics.totalCrew === 0;
  }

  logout(): void { this.authService.logout(); }

  manualNavigate(flightId: number, event: Event) {
    // Fallback navigation in case routerLink isn't triggering
    event.stopPropagation();
    if (!flightId && flightId !== 0) {
      this.notificationService.showError('Flight ID missing');
      return;
    }
    // Small defer to allow routerLink to process first; if not, we force navigate
    setTimeout(() => {
      const currentUrl = this.router.url;
      const target = `/admin/flights/edit/${flightId}`;
      if (currentUrl !== target) {
        this.router.navigate(['/admin/flights/edit', flightId]);
      }
    }, 10);
  }
}
