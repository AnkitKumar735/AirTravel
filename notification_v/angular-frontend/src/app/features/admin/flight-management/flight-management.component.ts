import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { FlightAdminService } from '../../../core/services/flight-admin.service';
import { NotificationService } from '../../../core/services/notification.service';
import { Flight, FlightStatus } from '../../../core/models/flight.model';

@Component({
  selector: 'app-flight-management',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="flight-management-container">
      <div class="container">
        <!-- Header -->
        <div class="management-header">
          <div class="header-content">
            <h1>Flight Management</h1>
            <p>View and manage all flights in the system</p>
          </div>
          <div class="header-actions">
            <button class="btn btn-success" (click)="navigateToCreate()">
              <i class="fas fa-plus me-2"></i>Add New Flight
            </button>
            <button class="btn btn-outline-primary" (click)="refreshFlights()">
              <i class="fas fa-sync me-2"></i>Refresh
            </button>
          </div>
        </div>

        <!-- Filter Section -->
        <div class="filter-section">
          <div class="filter-card">
            <h4>Filter Flights</h4>
            <div class="filter-controls">
              <select class="form-control" [(ngModel)]="selectedStatus" (change)="applyFilters()">
                <option value="">All Status</option>
                <option value="SCHEDULED">Scheduled</option>
                <option value="DELAYED">Delayed</option>
                <option value="DEPARTED">Departed</option>
                <option value="ARRIVED">Arrived</option>
                <option value="CANCELLED">Cancelled</option>
              </select>
              <input
                type="text"
                class="form-control"
                placeholder="Search by flight number..."
                [(ngModel)]="searchTerm"
                (input)="applyFilters()">
            </div>
          </div>
        </div>

        <!-- Loading State -->
        <div *ngIf="loading" class="loading-section">
          <div class="loading-spinner">
            <div class="spinner-border"></div>
            <p>Loading flights...</p>
          </div>
        </div>

        <!-- Flights List -->
        <div class="flights-list" *ngIf="!loading">
          <div *ngIf="filteredFlights.length === 0" class="empty-state">
            <i class="fas fa-plane-departure"></i>
            <h3>No Flights Found</h3>
            <p>No flights match your current filters or none have been created yet.</p>
            <button class="btn btn-primary" (click)="navigateToCreate()">
              <i class="fas fa-plus me-2"></i>Create First Flight
            </button>
          </div>

          <div *ngIf="filteredFlights.length > 0" class="flights-grid">
            <div *ngFor="let flight of filteredFlights; trackBy: trackByFlightId" class="flight-card">
              <div class="flight-header">
                <div class="flight-info">
                  <h4>{{ flight.flightNumber }}</h4>
                  <p class="route">{{ flight.originCity }} → {{ flight.destinationCity }}</p>
                </div>
                <div class="flight-status">
                  <span class="status-badge status-{{ flight.status.toLowerCase() }}">
                    {{ flight.status }}
                  </span>
                </div>
              </div>

              <div class="flight-body">
                <div class="flight-details">
                  <div class="detail-row">
                    <i class="fas fa-clock"></i>
                    <span>{{ formatDateTime(flight.departureTime) }}</span>
                  </div>
                  <div class="detail-row">
                    <i class="fas fa-arrow-right"></i>
                    <span>{{ formatDateTime(flight.arrivalTime) }}</span>
                  </div>
                  <div class="detail-row">
                    <i class="fas fa-users"></i>
                    <span>{{ flight.availableSeats || flight.totalSeats }} / {{ flight.totalSeats || flight.availableSeats }} seats</span>
                  </div>
                  <div class="detail-row">
                    <i class="fas fa-inr"></i>
                    <span>{{ flight.economyPrice || flight.businessPrice || flight.firstClassPrice || 'N/A' | number }}</span>
                  </div>
                </div>

                <div class="flight-classes" *ngIf="flight.economyPrice || flight.businessPrice || flight.firstClassPrice">
                  <div class="class-info" *ngIf="flight.economyPrice">
                    <span class="class-name">Economy</span>
                    <span class="class-price">₹{{ flight.economyPrice | number }}</span>
                  </div>
                  <div class="class-info" *ngIf="flight.businessPrice">
                    <span class="class-name">Business</span>
                    <span class="class-price">₹{{ flight.businessPrice | number }}</span>
                  </div>
                  <div class="class-info" *ngIf="flight.firstClassPrice">
                    <span class="class-name">First</span>
                    <span class="class-price">₹{{ flight.firstClassPrice | number }}</span>
                  </div>
                </div>

                <div class="flight-actions">
                  <button class="btn btn-sm btn-outline-primary" (click)="editFlight(flight)">
                    <i class="fas fa-edit me-1"></i>Edit
                  </button>
                  <button class="btn btn-sm btn-outline-warning" (click)="updateStatus(flight)">
                    <i class="fas fa-exchange-alt me-1"></i>Status
                  </button>
                  <button class="btn btn-sm btn-outline-info" (click)="viewBookings(flight)">
                    <i class="fas fa-list me-1"></i>Bookings
                  </button>
                  <button
                    class="btn btn-sm btn-outline-danger"
                    (click)="confirmDelete(flight)"
                    [disabled]="deletingId === flight.flightId">
                    <span *ngIf="deletingId === flight.flightId" class="spinner-border spinner-border-sm me-1"></span>
                    <i *ngIf="deletingId !== flight.flightId" class="fas fa-trash me-1"></i>
                    {{ deletingId === flight.flightId ? 'Deleting...' : 'Delete' }}
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Status Update Modal -->
        <div *ngIf="showStatusModal" class="modal-overlay" (click)="cancelStatusUpdate()">
          <div class="modal-content" (click)="$event.stopPropagation()">
            <div class="modal-header">
              <h5>Update Flight Status</h5>
              <button class="btn-close" (click)="cancelStatusUpdate()">×</button>
            </div>
            <div class="modal-body" *ngIf="flightToUpdate">
              <p>Update status for flight <strong>{{ flightToUpdate.flightNumber }}</strong></p>
              <div class="form-group">
                <label>New Status</label>
                <select class="form-control" [(ngModel)]="newStatus">
                  <option value="SCHEDULED">Scheduled</option>
                  <option value="DELAYED">Delayed</option>
                  <option value="DEPARTED">Departed</option>
                  <option value="ARRIVED">Arrived</option>
                  <option value="CANCELLED">Cancelled</option>
                </select>
              </div>
            </div>
            <div class="modal-footer">
              <button class="btn btn-secondary" (click)="cancelStatusUpdate()">Cancel</button>
              <button class="btn btn-primary" (click)="confirmStatusUpdate()">
                Update Status
              </button>
            </div>
          </div>
        </div>

        <!-- Delete Confirmation Modal -->
        <div *ngIf="showDeleteModal" class="modal-overlay" (click)="cancelDelete()">
          <div class="modal-content" (click)="$event.stopPropagation()">
            <div class="modal-header">
              <h5>Confirm Delete</h5>
              <button class="btn-close" (click)="cancelDelete()">×</button>
            </div>
            <div class="modal-body">
              <div class="alert alert-danger">
                <i class="fas fa-exclamation-triangle me-2"></i>
                <strong>Warning:</strong> This action cannot be undone.
              </div>
              <p>Are you sure you want to delete this flight?</p>
              <div class="flight-info-modal" *ngIf="flightToDelete">
                <strong>{{ flightToDelete.flightNumber }}</strong><br>
                {{ flightToDelete.originCity }} → {{ flightToDelete.destinationCity }}
              </div>
            </div>
            <div class="modal-footer">
              <button class="btn btn-secondary" (click)="cancelDelete()">Cancel</button>
              <button class="btn btn-danger" (click)="deleteFlight()">
                <i class="fas fa-trash me-2"></i>Delete Flight
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  styleUrl: './flight-management.component.scss'
})
export class FlightManagementComponent implements OnInit {
  flights: Flight[] = [];
  filteredFlights: Flight[] = [];
  loading = false;
  showDeleteModal = false;
  showStatusModal = false;
  flightToDelete: Flight | null = null;
  flightToUpdate: Flight | null = null;
  deletingId: number | null = null;
  selectedStatus = '';
  searchTerm = '';
  newStatus: FlightStatus = FlightStatus.SCHEDULED;

  constructor(
    private flightAdminService: FlightAdminService,
    private notificationService: NotificationService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadFlights();
  }

  loadFlights(): void {
    this.loading = true;
    this.flightAdminService.getAllFlights(0, 100).subscribe({
      next: (response) => {
        this.loading = false;
        if (response.success && response.data) {
          this.flights = response.data.content || [];
          console.log('=== FLIGHT MANAGEMENT COMPONENT - FLIGHTS LOADED ===');
          console.log('Number of flights loaded:', this.flights.length);
          this.flights.forEach((flight, index) => {
            console.log(`Flight ${index + 1}: ${flight.flightNumber}`);
            console.log('- Economy Price:', flight.economyPrice);
            console.log('- Business Price:', flight.businessPrice);
            console.log('- First Class Price:', flight.firstClassPrice);
            console.log('- Economy Seats:', flight.economySeats);
            console.log('- Business Seats:', flight.businessSeats);
            console.log('- First Class Seats:', flight.firstClassSeats);
            console.log('- Total Seats:', flight.totalSeats);
            console.log('- Available Seats:', flight.availableSeats);
            console.log('---');
          });
        } else {
          // Try to get from recent flights as fallback
          this.flightAdminService.getRecentFlights(100).subscribe({
            next: (recentResponse) => {
              if (recentResponse.success) {
                this.flights = recentResponse.data || [];
              }
              this.applyFilters();
            }
          });
        }
        this.applyFilters();
      },
      error: (error) => {
        this.loading = false;
        console.error('Error loading flights:', error);
        // Try to get stored flights as fallback
        this.flightAdminService.getRecentFlights(100).subscribe({
          next: (recentResponse) => {
            if (recentResponse.success) {
              this.flights = recentResponse.data || [];
              this.applyFilters();
            }
          },
          error: () => {
            this.notificationService.showError('Error loading flights data');
          }
        });
      }
    });
  }

  applyFilters(): void {
    let filtered = [...this.flights];

    // Filter by status
    if (this.selectedStatus) {
      filtered = filtered.filter(flight => flight.status === this.selectedStatus);
    }

    // Filter by search term
    if (this.searchTerm) {
      const term = this.searchTerm.toLowerCase();
      filtered = filtered.filter(flight =>
        flight.flightNumber.toLowerCase().includes(term) ||
        flight.originCity?.toLowerCase().includes(term) ||
        flight.destinationCity?.toLowerCase().includes(term)
      );
    }

    this.filteredFlights = filtered;
  }

  refreshFlights(): void {
    this.loadFlights();
    this.notificationService.showSuccess('Flights data refreshed');
  }

  navigateToCreate(): void {
    this.router.navigate(['/admin/flights/create']);
  }

  editFlight(flight: Flight): void {
    this.router.navigate(['/admin/flights/edit', flight.flightId]);
  }

  updateStatus(flight: Flight): void {
    this.flightToUpdate = flight;
    this.newStatus = flight.status;
    this.showStatusModal = true;
  }

  confirmStatusUpdate(): void {
    if (this.flightToUpdate && this.newStatus) {
      this.flightAdminService.updateFlightStatus(this.flightToUpdate.flightId, this.newStatus).subscribe({
        next: (response) => {
          if (response.success) {
            this.notificationService.showSuccess('Flight status updated successfully');
            // Update local array
            const index = this.flights.findIndex(f => f.flightId === this.flightToUpdate!.flightId);
            if (index !== -1) {
              this.flights[index].status = this.newStatus;
              this.applyFilters();
            }
          } else {
            this.notificationService.showError('Failed to update flight status');
          }
          this.cancelStatusUpdate();
        },
        error: (error) => {
          console.error('Error updating flight status:', error);
          this.notificationService.showError('Error updating flight status');
          this.cancelStatusUpdate();
        }
      });
    }
  }

  cancelStatusUpdate(): void {
    this.showStatusModal = false;
    this.flightToUpdate = null;
    this.newStatus = FlightStatus.SCHEDULED;
  }

  // Delete functionality implementation
  confirmDelete(flight: Flight): void {
    this.flightToDelete = flight;
    this.showDeleteModal = true;
  }

  cancelDelete(): void {
    this.showDeleteModal = false;
    this.flightToDelete = null;
  }

  deleteFlight(): void {
    if (!this.flightToDelete) return;

    const flightId = this.flightToDelete.flightId;
    console.log('Deleting flight:', this.flightToDelete.flightNumber);

    this.flightAdminService.deleteFlight(flightId).subscribe({
      next: (response) => {
        if (response.success) {
          this.notificationService.showSuccess('Flight deleted successfully and crew members have been freed');
          // Remove from local array
          this.flights = this.flights.filter(f => f.flightId !== flightId);
          this.applyFilters();
        } else {
          this.notificationService.showError('Failed to delete flight: ' + response.message);
        }
        this.cancelDelete();
      },
      error: (error) => {
        console.error('Error deleting flight:', error);
        this.notificationService.showError('Error deleting flight');
        this.cancelDelete();
      }
    });
  }

  formatDateTime(dateTime: string): string {
    if (!dateTime) return 'N/A';
    const date = new Date(dateTime);
    return date.toLocaleDateString('en-IN', {
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  trackByFlightId(index: number, flight: Flight): number {
    return flight.flightId;
  }

  goBack(): void {
    this.router.navigate(['/admin/dashboard']);
  }

  viewBookings(flight: Flight): void {
    this.router.navigate(['/admin/flights', flight.flightId, 'bookings']);
  }
}


