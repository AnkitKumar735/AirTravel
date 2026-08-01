import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { RouteService } from '../../../core/services/route.service';
import { NotificationService } from '../../../core/services/notification.service';
import { Route } from '../../../core/models/common.model';

@Component({
  selector: 'app-route-management',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  template: `
    <div class="route-management-container">
      <div class="container">
        <!-- Page Header -->
        <div class="page-header">
          <div class="header-content">
            <h1><i class="fas fa-route me-2"></i>Route Management</h1>
            <p>Manage flight routes with full CRUD operations</p>
          </div>
          <div class="header-actions">
            <button class="btn btn-primary" (click)="toggleCreate()" [disabled]="loading">
              <i class="fas fa-plus me-2"></i>Add New Route
            </button>
          </div>
        </div>

        <!-- Statistics Cards -->
        <div class="stats-row">
          <div class="stat-card">
            <div class="stat-icon">
              <i class="fas fa-route"></i>
            </div>
            <div class="stat-info">
              <h3>{{ routesList.length }}</h3>
              <p>Total Routes</p>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">
              <i class="fas fa-plane-departure"></i>
            </div>
            <div class="stat-info">
              <h3>{{ getUniqueOrigins().length }}</h3>
              <p>Origin Cities</p>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">
              <i class="fas fa-plane-arrival"></i>
            </div>
            <div class="stat-info">
              <h3>{{ getUniqueDestinations().length }}</h3>
              <p>Destination Cities</p>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">
              <i class="fas fa-road"></i>
            </div>
            <div class="stat-info">
              <h3>{{ getTotalDistance() | number:'1.0-0' }}</h3>
              <p>Total KM</p>
            </div>
          </div>
        </div>

        <!-- Create Route Form -->
        <div class="form-card" *ngIf="showCreateForm">
          <div class="form-header">
            <h3><i class="fas fa-plus me-2"></i>Add New Route</h3>
            <button class="btn btn-outline-secondary btn-sm" (click)="cancelCreate()">
              <i class="fas fa-times"></i>
            </button>
          </div>
          <form [formGroup]="routeForm" (ngSubmit)="onSubmit()" class="route-form">
            <div class="form-row">
              <div class="form-group">
                <label for="routeCode">Route Code *</label>
                <input
                  type="text"
                  id="routeCode"
                  formControlName="routeCode"
                  class="form-control"
                  placeholder="e.g., DEL-BOM"
                  [class.is-invalid]="routeCode?.invalid && routeCode?.touched">
                <div *ngIf="routeCode?.invalid && routeCode?.touched" class="invalid-feedback">
                  <small *ngIf="routeCode?.errors?.['required']">Route code is required</small>
                  <small *ngIf="routeCode?.errors?.['pattern']">Please enter a valid route code (e.g., DEL-BOM)</small>
                </div>
              </div>

              <div class="form-group">
                <label for="distanceKm">Distance (KM) *</label>
                <input
                  type="number"
                  id="distanceKm"
                  formControlName="distanceKm"
                  class="form-control"
                  placeholder="e.g., 1400"
                  min="1"
                  max="20000"
                  [class.is-invalid]="distanceKm?.invalid && distanceKm?.touched">
                <div *ngIf="distanceKm?.invalid && distanceKm?.touched" class="invalid-feedback">
                  <small *ngIf="distanceKm?.errors?.['required']">Distance is required</small>
                  <small *ngIf="distanceKm?.errors?.['min']">Distance must be at least 1 KM</small>
                  <small *ngIf="distanceKm?.errors?.['max']">Distance cannot exceed 20,000 KM</small>
                </div>
              </div>

              <div class="form-group">
                <label for="estimatedDurationMinutes">Duration (Minutes) *</label>
                <input
                  type="number"
                  id="estimatedDurationMinutes"
                  formControlName="estimatedDurationMinutes"
                  class="form-control"
                  placeholder="e.g., 120"
                  min="15"
                  max="1800"
                  [class.is-invalid]="estimatedDurationMinutes?.invalid && estimatedDurationMinutes?.touched">
                <div *ngIf="estimatedDurationMinutes?.invalid && estimatedDurationMinutes?.touched" class="invalid-feedback">
                  <small *ngIf="estimatedDurationMinutes?.errors?.['required']">Duration is required</small>
                  <small *ngIf="estimatedDurationMinutes?.errors?.['min']">Duration must be at least 15 minutes</small>
                  <small *ngIf="estimatedDurationMinutes?.errors?.['max']">Duration cannot exceed 30 hours</small>
                </div>
              </div>
            </div>

            <div class="form-row">
              <div class="form-group">
                <label for="originCity">Origin City *</label>
                <select
                  id="originCity"
                  formControlName="originCity"
                  class="form-control"
                  [class.is-invalid]="originCity?.invalid && originCity?.touched">
                  <option value="">Select Origin City</option>
                  <option *ngFor="let city of cities" [value]="city">{{ city }}</option>
                </select>
                <div *ngIf="originCity?.invalid && originCity?.touched" class="invalid-feedback">
                  <small>Please select origin city</small>
                </div>
              </div>

              <div class="form-group">
                <label for="destinationCity">Destination City *</label>
                <select
                  id="destinationCity"
                  formControlName="destinationCity"
                  class="form-control"
                  [class.is-invalid]="destinationCity?.invalid && destinationCity?.touched">
                  <option value="">Select Destination City</option>
                  <option *ngFor="let city of cities" [value]="city">{{ city }}</option>
                </select>
                <div *ngIf="destinationCity?.invalid && destinationCity?.touched" class="invalid-feedback">
                  <small>Please select destination city</small>
                </div>
              </div>
            </div>

            <div class="form-row">
              <div class="form-group">
                <label for="originAirport">Origin Airport Code *</label>
                <input
                  type="text"
                  id="originAirport"
                  formControlName="originAirport"
                  class="form-control"
                  placeholder="e.g., DEL"
                  [class.is-invalid]="originAirport?.invalid && originAirport?.touched">
                <div *ngIf="originAirport?.invalid && originAirport?.touched" class="invalid-feedback">
                  <small *ngIf="originAirport?.errors?.['required']">Origin airport is required</small>
                  <small *ngIf="originAirport?.errors?.['pattern']">Please enter a valid airport code (3 letters)</small>
                </div>
              </div>

              <div class="form-group">
                <label for="destinationAirport">Destination Airport Code *</label>
                <input
                  type="text"
                  id="destinationAirport"
                  formControlName="destinationAirport"
                  class="form-control"
                  placeholder="e.g., BOM"
                  [class.is-invalid]="destinationAirport?.invalid && destinationAirport?.touched">
                <div *ngIf="destinationAirport?.invalid && destinationAirport?.touched" class="invalid-feedback">
                  <small *ngIf="destinationAirport?.errors?.['required']">Destination airport is required</small>
                  <small *ngIf="destinationAirport?.errors?.['pattern']">Please enter a valid airport code (3 letters)</small>
                </div>
              </div>
            </div>

            <div class="form-actions">
              <button type="button" class="btn btn-outline-secondary" (click)="cancelCreate()">
                <i class="fas fa-times me-2"></i>Cancel
              </button>
              <button
                type="submit"
                [disabled]="!routeForm.valid || isSubmitting"
                class="btn btn-success">
                <span *ngIf="isSubmitting" class="spinner-border spinner-border-sm me-2"></span>
                <i *ngIf="!isSubmitting" class="fas fa-plus me-2"></i>
                {{ isSubmitting ? 'Adding Route...' : 'Add Route' }}
              </button>
            </div>
          </form>
        </div>

        <!-- Routes List -->
        <div class="data-card">
          <div class="data-header">
            <h3><i class="fas fa-list me-2"></i>Flight Routes</h3>
            <div class="data-actions">
              <button class="btn btn-outline-primary btn-sm" (click)="reload()" [disabled]="loading">
                <i class="fas fa-sync-alt" [class.fa-spin]="loading"></i>
                {{ loading ? 'Loading...' : 'Refresh' }}
              </button>
            </div>
          </div>

          <!-- Loading State -->
          <div *ngIf="loading" class="loading-state">
            <div class="spinner-border text-primary"></div>
            <p>Loading routes...</p>
          </div>

          <!-- Empty State -->
          <div *ngIf="!loading && routesList.length === 0" class="empty-state">
            <i class="fas fa-route fa-3x"></i>
            <h4>No Routes Found</h4>
            <p>Start by adding your first flight route.</p>
            <button class="btn btn-primary" (click)="toggleCreate()">
              <i class="fas fa-plus me-2"></i>Add First Route
            </button>
          </div>

          <!-- Routes Table -->
          <div *ngIf="!loading && routesList.length > 0" class="routes-table-container">
            <table class="routes-table">
              <thead>
                <tr>
                  <th>Route Code</th>
                  <th>Origin</th>
                  <th>Destination</th>
                  <th>Distance</th>
                  <th>Duration</th>
                  <th>Created</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                <tr *ngFor="let route of routesList; trackBy: trackByRouteId" class="route-row">
                  <td>
                    <div class="route-code">
                      <strong>{{ route.routeCode }}</strong>
                    </div>
                  </td>
                  <td>
                    <div class="location-info">
                      <div class="city">{{ route.originCity }}</div>
                      <div class="airport">{{ route.originAirport }}</div>
                    </div>
                  </td>
                  <td>
                    <div class="location-info">
                      <div class="city">{{ route.destinationCity }}</div>
                      <div class="airport">{{ route.destinationAirport }}</div>
                    </div>
                  </td>
                  <td>
                    <div class="distance">
                      <i class="fas fa-road me-1"></i>
                      {{ route.distanceKm | number:'1.0-0' }} km
                    </div>
                  </td>
                  <td>
                    <div class="duration">
                      <i class="fas fa-clock me-1"></i>
                      {{ formatDuration(route.estimatedDurationMinutes) }}
                    </div>
                  </td>
                  <td>
                    <div class="created-date">
                      {{ formatDate(route.createdAt) }}
                    </div>
                  </td>
                  <td>
                    <div class="route-actions">
                      <button class="btn btn-outline-primary btn-sm" (click)="openEdit(route)">
                        <i class="fas fa-edit"></i>
                      </button>
                      <button
                        class="btn btn-outline-danger btn-sm"
                        (click)="confirmDelete(route)"
                        [disabled]="deletingRoute === route.routeId">
                        <span *ngIf="deletingRoute === route.routeId" class="spinner-border spinner-border-sm"></span>
                        <i *ngIf="deletingRoute !== route.routeId" class="fas fa-trash"></i>
                      </button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>

    <!-- Edit Modal -->
    <div class="modal" [class.show]="showEditModal" *ngIf="showEditModal">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h5><i class="fas fa-edit me-2"></i>Edit Route</h5>
            <button class="btn-close" (click)="closeEdit()"></button>
          </div>
          <div class="modal-body" *ngIf="editModel">
            <form class="edit-form">
              <div class="form-group">
                <label for="editRouteCode">Route Code</label>
                <input type="text" id="editRouteCode" name="routeCode" [(ngModel)]="editModel.routeCode" class="form-control">
              </div>
              <div class="form-group">
                <label for="editOriginCity">Origin City</label>
                <select id="editOriginCity" name="originCity" [(ngModel)]="editModel.originCity" class="form-control">
                  <option *ngFor="let city of cities" [value]="city">{{ city }}</option>
                </select>
              </div>
              <div class="form-group">
                <label for="editDestinationCity">Destination City</label>
                <select id="editDestinationCity" name="destinationCity" [(ngModel)]="editModel.destinationCity" class="form-control">
                  <option *ngFor="let city of cities" [value]="city">{{ city }}</option>
                </select>
              </div>
              <div class="form-group">
                <label for="editOriginAirport">Origin Airport</label>
                <input type="text" id="editOriginAirport" name="originAirport" [(ngModel)]="editModel.originAirport" class="form-control">
              </div>
              <div class="form-group">
                <label for="editDestinationAirport">Destination Airport</label>
                <input type="text" id="editDestinationAirport" name="destinationAirport" [(ngModel)]="editModel.destinationAirport" class="form-control">
              </div>
              <div class="form-group">
                <label for="editDistance">Distance (KM)</label>
                <input type="number" id="editDistance" name="distanceKm" [(ngModel)]="editModel.distanceKm" class="form-control" min="1">
              </div>
              <div class="form-group">
                <label for="editDuration">Duration (Minutes)</label>
                <input type="number" id="editDuration" name="estimatedDurationMinutes" [(ngModel)]="editModel.estimatedDurationMinutes" class="form-control" min="15">
              </div>
            </form>
          </div>
          <div class="modal-footer">
            <button class="btn btn-secondary" (click)="closeEdit()" [disabled]="savingEdit">Cancel</button>
            <button class="btn btn-primary" (click)="saveEdit()" [disabled]="savingEdit">
              <span *ngIf="savingEdit" class="spinner-border spinner-border-sm me-2"></span>
              {{ savingEdit ? 'Saving...' : 'Save Changes' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Delete Confirmation Modal -->
    <div class="modal" [class.show]="showDeleteModal" *ngIf="showDeleteModal">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h5><i class="fas fa-exclamation-triangle text-warning me-2"></i>Confirm Delete</h5>
          </div>
          <div class="modal-body" *ngIf="routeToDelete">
            <p>Are you sure you want to delete this route?</p>
            <div class="route-summary">
              <strong>{{ routeToDelete.routeCode }}</strong><br>
              {{ routeToDelete.originCity }} ({{ routeToDelete.originAirport }}) → {{ routeToDelete.destinationCity }} ({{ routeToDelete.destinationAirport }})<br>
              <small>{{ routeToDelete.distanceKm }} km • {{ formatDuration(routeToDelete.estimatedDurationMinutes) }}</small>
            </div>
            <div class="alert alert-warning">
              <i class="fas fa-exclamation-triangle"></i>
              This action cannot be undone. The route will be permanently removed from the system.
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn btn-secondary" (click)="cancelDelete()">Cancel</button>
            <button class="btn btn-danger" (click)="deleteRoute(routeToDelete!)">
              <i class="fas fa-trash me-2"></i>Delete Route
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Backdrop -->
    <div class="modal-backdrop" [class.show]="showEditModal || showDeleteModal" *ngIf="showEditModal || showDeleteModal" (click)="closeModals()"></div>
  `,
  styleUrl: './route-management.component.scss'
})
export class RouteManagementComponent implements OnInit {
  routesList: Route[] = [];
  loading = false;
  isSubmitting = false;
  showCreateForm = false;
  showEditModal = false;
  showDeleteModal = false;
  editModel: any = null;
  savingEdit = false;
  deletingRoute: number | null = null;
  routeToDelete: Route | null = null;

  routeForm: FormGroup;

  cities: string[] = [
    'Mumbai', 'Delhi', 'Bangalore', 'Chennai', 'Kolkata',
    'Hyderabad', 'Pune', 'Ahmedabad', 'Jaipur', 'Surat',
    'Lucknow', 'Kanpur', 'Nagpur', 'Indore', 'Thane',
    'Bhopal', 'Visakhapatnam', 'Pimpri-Chinchwad', 'Patna', 'Vadodara'
  ];

  constructor(
    private routeService: RouteService,
    private notificationService: NotificationService,
    private router: Router,
    private fb: FormBuilder,
    private cdr: ChangeDetectorRef
  ) {
    this.routeForm = this.fb.group({
      routeCode: ['', [Validators.required, Validators.pattern(/^[A-Z]{3}-[A-Z]{3}$/)]],
      originCity: ['', Validators.required],
      destinationCity: ['', Validators.required],
      originAirport: ['', [Validators.required, Validators.pattern(/^[A-Z]{3}$/)]],
      destinationAirport: ['', [Validators.required, Validators.pattern(/^[A-Z]{3}$/)]],
      distanceKm: ['', [Validators.required, Validators.min(1), Validators.max(20000)]],
      estimatedDurationMinutes: ['', [Validators.required, Validators.min(15), Validators.max(1800)]]
    });
  }

  ngOnInit(): void {
    this.loadRoutes();
    this.setupFormValidation();
  }

  setupFormValidation(): void {
    // Prevent same origin and destination
    this.routeForm.get('originCity')?.valueChanges.subscribe((origin) => {
      const destination = this.routeForm.get('destinationCity')?.value;
      if (origin && destination && origin === destination) {
        this.routeForm.get('destinationCity')?.setValue('');
        this.notificationService.showWarning('Destination cannot be the same as origin');
      }
    });

    this.routeForm.get('destinationCity')?.valueChanges.subscribe((destination) => {
      const origin = this.routeForm.get('originCity')?.value;
      if (origin && destination && origin === destination) {
        this.routeForm.get('destinationCity')?.setValue('');
        this.notificationService.showWarning('Destination cannot be the same as origin');
      }
    });
  }

  loadRoutes(): void {
    this.loading = true;
    this.routeService.getAllRoutes().subscribe({
      next: (routes) => {
        this.loading = false;
        this.routesList = routes || [];
      },
      error: (error) => {
        this.loading = false;
        console.error('Error loading routes:', error);
        this.notificationService.showError('Failed to load routes');
      }
    });
  }

  toggleCreate(): void {
    this.showCreateForm = !this.showCreateForm;
    if (this.showCreateForm) {
      this.routeForm.reset();
    }
  }

  cancelCreate(): void {
    this.showCreateForm = false;
    this.routeForm.reset();
  }

  onSubmit(): void {
    if (this.routeForm.valid && !this.isSubmitting) {
      this.isSubmitting = true;
      const routeData = {
        routeCode: this.routeForm.value.routeCode,
        originCity: this.routeForm.value.originCity,
        destinationCity: this.routeForm.value.destinationCity,
        originAirport: this.routeForm.value.originAirport,
        destinationAirport: this.routeForm.value.destinationAirport,
        distanceKm: parseInt(this.routeForm.value.distanceKm),
        estimatedDurationMinutes: parseInt(this.routeForm.value.estimatedDurationMinutes)
      };

      this.routeService.createRoute(routeData).subscribe({
        next: (response) => {
          this.isSubmitting = false;
          if (response.success) {
            this.notificationService.showSuccess('Route created successfully');
            this.loadRoutes();
            this.cancelCreate();
          } else {
            this.notificationService.showError(response.message || 'Failed to create route');
          }
        },
        error: (error) => {
          this.isSubmitting = false;
          console.error('Error creating route:', error);
          this.notificationService.showError('Failed to create route');
        }
      });
    }
  }

  reload(): void {
    this.loadRoutes();
    this.notificationService.showSuccess('Route data refreshed');
  }

  openEdit(route: Route): void {
    console.log('Opening edit modal for route:', route);
    this.editModel = { ...route };
    this.showEditModal = true;
    console.log('showEditModal set to:', this.showEditModal);

    // Force change detection and add slight delay
    setTimeout(() => {
      console.log('Modal should be visible now. showEditModal:', this.showEditModal);
      const modalElement = document.querySelector('.modal.show');
      console.log('Modal element found:', modalElement);
    }, 100);
  }

  closeEdit(): void {
    if (this.savingEdit) return;
    this.showEditModal = false;
    this.editModel = null;
  }

  saveEdit(): void {
    if (!this.editModel) return;
    this.savingEdit = true;

    this.routeService.updateRoute(this.editModel.routeId, this.editModel).subscribe({
      next: (response) => {
        this.savingEdit = false;
        const updated = (response as any).data || (response as any).route; // fallback if mapping missed
        if (response.success && updated) {
          this.notificationService.showSuccess('Route updated successfully');
          // Update local list immediately for snappy UI
            this.routesList = this.routesList.map(r => r.routeId === updated.routeId ? updated : r);
          this.cdr.detectChanges(); // ensure view refreshes before modal closes
          // Force full reload to fetch any computed fields from backend (e.g., updatedAt)
          this.loadRoutes();
          this.closeEdit();
        } else {
          this.notificationService.showError(response.message || 'Failed to update route');
        }
      },
      error: (error) => {
        this.savingEdit = false;
        console.error('Error updating route:', error);
        this.notificationService.showError('Failed to update route');
      }
    });
  }

  confirmDelete(route: Route): void {
    this.routeToDelete = route;
    this.showDeleteModal = true;
  }

  cancelDelete(): void {
    this.routeToDelete = null;
    this.showDeleteModal = false;
  }

  deleteRoute(route: Route): void {
    if (this.deletingRoute === route.routeId) return;

    this.deletingRoute = route.routeId;
    this.showDeleteModal = false;

    this.routeService.deleteRoute(route.routeId).subscribe({
      next: (response) => {
        this.deletingRoute = null;
        if (response.success) {
          this.notificationService.showSuccess('Route deleted successfully');
          this.routesList = this.routesList.filter(r => r.routeId !== route.routeId);
        } else {
          this.notificationService.showError(response.message || 'Delete failed');
        }
      },
      error: () => {
        this.deletingRoute = null;
        this.notificationService.showError('Delete failed');
      }
    });
  }

  closeModals(): void {
    this.closeEdit();
    this.cancelDelete();
  }

  getUniqueOrigins(): string[] {
    return [...new Set(this.routesList.map(route => route.originCity))];
  }

  getUniqueDestinations(): string[] {
    return [...new Set(this.routesList.map(route => route.destinationCity))];
  }

  getTotalDistance(): number {
    return this.routesList.reduce((total, route) => total + route.distanceKm, 0);
  }

  trackByRouteId(index: number, route: Route): number {
    return route.routeId;
  }

  formatDate(dateString: string): string {
    if (!dateString) return 'N/A';
    return new Date(dateString).toLocaleDateString();
  }

  formatDuration(minutes: number): string {
    const hours = Math.floor(minutes / 60);
    const mins = minutes % 60;
    if (hours === 0) return `${mins}min`;
    if (mins === 0) return `${hours}h`;
    return `${hours}h ${mins}min`;
  }

  goBack(): void {
    this.router.navigate(['/admin/dashboard']);
  }

  // Form getters for validation
  get routeCode() { return this.routeForm.get('routeCode'); }
  get originCity() { return this.routeForm.get('originCity'); }
  get destinationCity() { return this.routeForm.get('destinationCity'); }
  get originAirport() { return this.routeForm.get('originAirport'); }
  get destinationAirport() { return this.routeForm.get('destinationAirport'); }
  get distanceKm() { return this.routeForm.get('distanceKm'); }
  get estimatedDurationMinutes() { return this.routeForm.get('estimatedDurationMinutes'); }
}
