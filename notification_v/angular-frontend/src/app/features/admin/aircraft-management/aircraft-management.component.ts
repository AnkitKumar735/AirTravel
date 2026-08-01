import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AircraftService } from '../../../core/services/aircraft.service';
import { NotificationService } from '../../../core/services/notification.service';
import { ManufacturerSeatConfigService, ManufacturerSeatConfig } from '../../../core/services/manufacturer-seat-config.service';
import { Aircraft, AircraftStatus } from '../../../core/models/common.model';

@Component({
  selector: 'app-aircraft-management',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  template: `
    <div class="aircraft-management-container">
      <div class="container">
        <!-- Page Header -->
        <div class="page-header">
          <div class="header-content">
            <h1><i class="fas fa-plane me-2"></i>Aircraft Management</h1>
            <p>Manage your fleet of aircraft with full CRUD operations</p>
          </div>
          <div class="header-actions">
            <button class="btn btn-primary" (click)="navigateToCreateAircraft()" [disabled]="loading">
              <i class="fas fa-plus me-2"></i>Add New Aircraft
            </button>
          </div>
        </div>

        <!-- Statistics Cards -->
        <div class="stats-row">
          <div class="stat-card">
            <div class="stat-icon">
              <i class="fas fa-plane"></i>
            </div>
            <div class="stat-info">
              <h3>{{ aircraftList.length }}</h3>
              <p>Total Aircraft</p>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">
              <i class="fas fa-check-circle text-success"></i>
            </div>
            <div class="stat-info">
              <h3>{{ getAircraftByStatus(AircraftStatus.ACTIVE).length }}</h3>
              <p>Active Aircraft</p>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">
              <i class="fas fa-wrench text-warning"></i>
            </div>
            <div class="stat-info">
              <h3>{{ getAircraftByStatus(AircraftStatus.MAINTENANCE).length }}</h3>
              <p>In Maintenance</p>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">
              <i class="fas fa-times-circle text-danger"></i>
            </div>
            <div class="stat-info">
              <h3>{{ getAircraftByStatus(AircraftStatus.INACTIVE).length }}</h3>
              <p>Inactive</p>
            </div>
          </div>
        </div>

        <!-- Create Aircraft Form - WITH MANUFACTURER-BASED SEAT CONFIGURATION -->
        <div class="form-card" *ngIf="showCreateForm">
          <div class="form-header">
            <h3><i class="fas fa-plus me-2"></i>Add New Aircraft</h3>
            <button class="btn btn-outline-secondary btn-sm" (click)="cancelCreate()">
              <i class="fas fa-times"></i>
            </button>
          </div>
          <form [formGroup]="aircraftForm" (ngSubmit)="onSubmit()" class="aircraft-form">
            <div class="form-row">
              <div class="form-group">
                <label for="aircraftCode">Aircraft Code *</label>
                <input
                  type="text"
                  id="aircraftCode"
                  formControlName="aircraftCode"
                  class="form-control"
                  placeholder="e.g., AI-001"
                  [class.is-invalid]="aircraftCode?.invalid && aircraftCode?.touched">
                <div *ngIf="aircraftCode?.invalid && aircraftCode?.touched" class="invalid-feedback">
                  <small *ngIf="aircraftCode?.errors?.['required']">Aircraft code is required</small>
                  <small *ngIf="aircraftCode?.errors?.['pattern']">Please enter a valid aircraft code (e.g., AI-001)</small>
                </div>
              </div>

              <div class="form-group">
                <label for="manufacturer">Manufacturer *</label>
                <select
                  id="manufacturer"
                  formControlName="manufacturer"
                  class="form-control"
                  (change)="onManufacturerChange()"
                  [class.is-invalid]="manufacturer?.invalid && manufacturer?.touched">
                  <option value="">Select Manufacturer</option>
                  <option *ngFor="let mfg of manufacturers" [value]="mfg">{{ mfg }}</option>
                </select>
                <div *ngIf="manufacturer?.invalid && manufacturer?.touched" class="invalid-feedback">
                  <small>Please select a manufacturer</small>
                </div>
              </div>

              <div class="form-group">
                <label for="model">Model *</label>
                <input
                  type="text"
                  id="model"
                  formControlName="model"
                  class="form-control"
                  placeholder="e.g., 737-800"
                  [class.is-invalid]="model?.invalid && model?.touched">
                <div *ngIf="model?.invalid && model?.touched" class="invalid-feedback">
                  <small>Model is required</small>
                </div>
              </div>
            </div>

            <!-- Seat Configuration Section - Auto-populated based on manufacturer -->
            <div class="form-section" *ngIf="selectedManufacturerConfig">
              <h4>Seat Configuration (Auto-configured for {{ selectedManufacturerConfig.manufacturer }})</h4>
              <div class="alert alert-info">
                <i class="fas fa-info-circle me-2"></i>
                <strong>Fixed Configuration:</strong> Seat layout is automatically configured based on the selected manufacturer and cannot be modified.
              </div>

              <div class="seat-config-display">
                <div class="seat-class">
                  <div class="seat-icon"><i class="fas fa-chair"></i></div>
                  <div class="seat-details">
                    <span class="class-name">Economy Class</span>
                    <span class="seat-count">{{ selectedManufacturerConfig.economySeats }} seats</span>
                  </div>
                </div>
                <div class="seat-class">
                  <div class="seat-icon"><i class="fas fa-chair"></i></div>
                  <div class="seat-details">
                    <span class="class-name">Business Class</span>
                    <span class="seat-count">{{ selectedManufacturerConfig.businessSeats }} seats</span>
                  </div>
                </div>
                <div class="seat-class">
                  <div class="seat-icon"><i class="fas fa-chair"></i></div>
                  <div class="seat-details">
                    <span class="class-name">First Class</span>
                    <span class="seat-count">{{ selectedManufacturerConfig.firstClassSeats }} seats</span>
                  </div>
                </div>
                <div class="seat-total">
                  <strong>Total Capacity: {{ selectedManufacturerConfig.totalCapacity }} seats</strong>
                </div>
              </div>
            </div>

            <div class="form-actions">
              <button type="button" class="btn btn-outline-secondary" (click)="cancelCreate()">
                <i class="fas fa-times me-2"></i>Cancel
              </button>
              <button
                type="submit"
                [disabled]="!aircraftForm.valid || isSubmitting || !selectedManufacturerConfig"
                class="btn btn-success">
                <span *ngIf="isSubmitting" class="spinner-border spinner-border-sm me-2"></span>
                <i *ngIf="!isSubmitting" class="fas fa-plus me-2"></i>
                {{ isSubmitting ? 'Adding Aircraft...' : 'Add Aircraft' }}
              </button>
            </div>
          </form>
        </div>

        <!-- Aircraft List -->
        <div class="data-card">
          <div class="data-header">
            <h3><i class="fas fa-list me-2"></i>Aircraft Fleet</h3>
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
            <p>Loading aircraft...</p>
          </div>

          <!-- Empty State -->
          <div *ngIf="!loading && aircraftList.length === 0" class="empty-state">
            <i class="fas fa-plane fa-3x"></i>
            <h4>No Aircraft Found</h4>
            <p>Start by adding your first aircraft to the fleet.</p>
            <button class="btn btn-primary" (click)="toggleCreate()">
              <i class="fas fa-plus me-2"></i>Add First Aircraft
            </button>
          </div>

          <!-- Aircraft Cards -->
          <div *ngIf="!loading && aircraftList.length > 0" class="aircraft-grid">
            <div *ngFor="let aircraft of aircraftList; trackBy: trackByAircraftId" class="aircraft-card">
              <div class="aircraft-header">
                <div class="aircraft-info">
                  <h4>{{ aircraft.aircraftCode }}</h4>
                  <p>{{ aircraft.manufacturer }} {{ aircraft.model }}</p>
                </div>
                <div class="aircraft-status">
                  <span class="status-badge" [ngClass]="getStatusClass(aircraft.status)">
                    {{ aircraft.status }}
                  </span>
                </div>
              </div>

              <div class="aircraft-details">
                <div class="detail-item">
                  <i class="fas fa-users"></i>
                  <span>{{ aircraft.capacity }} passengers</span>
                </div>
                <div class="detail-item" *ngIf="aircraft.economySeats">
                  <i class="fas fa-chair"></i>
                  <span>E:{{ aircraft.economySeats }} B:{{ aircraft.businessSeats }} F:{{ aircraft.firstClassSeats }}</span>
                </div>
                <div class="detail-item" *ngIf="aircraft.createdAt">
                  <i class="fas fa-clock"></i>
                  <span>Added: {{ formatDate(aircraft.createdAt) }}</span>
                </div>
              </div>

              <div class="aircraft-actions">
                <button class="btn btn-outline-primary btn-sm" (click)="openEdit(aircraft)" type="button">
                  <i class="fas fa-edit"></i> Edit
                </button>
                <div class="dropdown" [class.show]="statusMenuFor === aircraft.aircraftId">
                  <button
                    class="btn btn-outline-secondary btn-sm dropdown-toggle"
                    type="button"
                    (click)="openStatusMenu(aircraft)"
                    [disabled]="updatingStatus">
                    <i class="fas fa-cog"></i> Status
                  </button>
                  <div class="dropdown-menu" [class.show]="statusMenuFor === aircraft.aircraftId">
                    <button class="dropdown-item" type="button" (click)="changeStatus(aircraft, 'ACTIVE')"
                            [class.active]="aircraft.status === 'ACTIVE'">
                      <i class="fas fa-check-circle text-success"></i> Active
                    </button>
                    <button class="dropdown-item" type="button" (click)="changeStatus(aircraft, 'MAINTENANCE')"
                            [class.active]="aircraft.status === 'MAINTENANCE'">
                      <i class="fas fa-wrench text-warning"></i> Maintenance
                    </button>
                    <button class="dropdown-item" type="button" (click)="changeStatus(aircraft, 'INACTIVE')"
                            [class.active]="aircraft.status === 'INACTIVE'">
                      <i class="fas fa-times-circle text-danger"></i> Inactive
                    </button>
                  </div>
                </div>
                <button
                  class="btn btn-outline-danger btn-sm"
                  type="button"
                  (click)="confirmDelete(aircraft)"
                  [disabled]="deletingAircraft === aircraft.aircraftId">
                  <span *ngIf="deletingAircraft === aircraft.aircraftId" class="spinner-border spinner-border-sm"></span>
                  <i *ngIf="deletingAircraft !== aircraft.aircraftId" class="fas fa-trash"></i>
                  Delete
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Edit Modal - WITH DETAILED SEAT CONFIGURATION -->
    <div class="modal-overlay" *ngIf="showEditModal" (click)="closeEdit()">
      <div class="modal-content wide show" (click)="$event.stopPropagation()">
        <div class="modal-header">
          <h5><i class="fas fa-edit me-2"></i>Edit Aircraft Seat Configuration</h5>
          <button class="btn-close" type="button" (click)="closeEdit()">×</button>
        </div>
        <div class="modal-body" *ngIf="editModel">
          <form class="edit-form" (ngSubmit)="saveEdit()" #editForm="ngForm">
            <!-- Aircraft Basic Info -->
            <div class="form-section">
              <h6>Aircraft Information</h6>
              <div class="form-row">
                <div class="form-group">
                  <label for="editAircraftCode">Aircraft Code</label>
                  <input type="text" id="editAircraftCode" [(ngModel)]="editModel.aircraftCode" name="editAircraftCode" class="form-control" required />
                </div>
                <div class="form-group">
                  <label for="editManufacturer">Manufacturer</label>
                  <select id="editManufacturer" [(ngModel)]="editModel.manufacturer" name="editManufacturer" class="form-control" required disabled>
                    <option *ngFor="let mfg of manufacturers" [value]="mfg">{{ mfg }}</option>
                  </select>
                  <small class="text-muted">Manufacturer locked (seat config fixed)</small>
                </div>
              </div>
              <div class="form-row">
                <div class="form-group">
                  <label for="editModel">Model</label>
                  <input type="text" id="editModel" [(ngModel)]="editModel.model" name="editModel" class="form-control" required />
                </div>
                <div class="form-group">
                  <label for="editStatus">Status</label>
                  <select id="editStatus" [(ngModel)]="editModel.status" name="editStatus" class="form-control" required>
                    <option value="ACTIVE">Active</option>
                    <option value="MAINTENANCE">Under Maintenance</option>
                    <option value="INACTIVE">Inactive</option>
                  </select>
                </div>
              </div>
            </div>

            <!-- Seat Configuration Section (Read Only) -->
            <div class="form-section">
              <h6>Seat Configuration (Locked)</h6>
              <div class="alert alert-info mb-3">
                <i class="fas fa-lock me-2"></i>
                Seat configuration is fixed based on the original manufacturer specification. To change seating, decommission and recreate the aircraft definition.
              </div>

                <div class="locked-seat-config">
                  <div class="seat-cards">
                    <div class="seat-card economy" *ngIf="editModel.economySeats">
                      <div class="icon"><i class="fas fa-chair"></i></div>
                      <div class="meta">
                        <h5>Economy</h5>
                        <p>{{ editModel.economySeats }} seats</p>
                      </div>
                    </div>
                    <div class="seat-card business" *ngIf="editModel.businessSeats">
                      <div class="icon"><i class="fas fa-crown"></i></div>
                      <div class="meta">
                        <h5>Business</h5>
                        <p>{{ editModel.businessSeats }} seats</p>
                      </div>
                    </div>
                    <div class="seat-card first" *ngIf="editModel.firstClassSeats">
                      <div class="icon"><i class="fas fa-gem"></i></div>
                      <div class="meta">
                        <h5>First Class</h5>
                        <p>{{ editModel.firstClassSeats }} seats</p>
                      </div>
                    </div>
                  </div>

                  <div class="seat-distribution" *ngIf="getEditTotalCapacity() > 0">
                    <div class="distribution-bar">
                      <div class="segment economy" *ngIf="editModel.economySeats" [style.flex]="editModel.economySeats">
                        <!-- Removed inline percent display to avoid duplication with legend -->
                      </div>
                      <div class="segment business" *ngIf="editModel.businessSeats" [style.flex]="editModel.businessSeats">
                        <!-- Removed inline percent display to avoid duplication with legend -->
                      </div>
                      <div class="segment first" *ngIf="editModel.firstClassSeats" [style.flex]="editModel.firstClassSeats">
                        <!-- Removed inline percent display to avoid duplication with legend -->
                      </div>
                    </div>
                    <ul class="distribution-legend">
                      <li *ngIf="editModel.economySeats"><span class="dot economy"></span>Economy: {{ editModel.economySeats }} ({{ getEditSeatPercent(editModel.economySeats) }}%)</li>
                      <li *ngIf="editModel.businessSeats"><span class="dot business"></span>Business: {{ editModel.businessSeats }} ({{ getEditSeatPercent(editModel.businessSeats) }}%)</li>
                      <li *ngIf="editModel.firstClassSeats"><span class="dot first"></span>First: {{ editModel.firstClassSeats }} ({{ getEditSeatPercent(editModel.firstClassSeats) }}%)</li>
                    </ul>
                    <div class="total-capacity mt-2"><strong>Total Capacity: {{ getEditTotalCapacity() }} seats</strong></div>
                  </div>
                </div>
            </div>

            <div class="modal-footer">
              <button type="button" class="btn btn-secondary" (click)="closeEdit()" [disabled]="savingEdit">Cancel</button>
              <button type="submit" class="btn btn-primary" [disabled]="savingEdit || editForm.invalid">
                <span *ngIf="savingEdit" class="spinner-border spinner-border-sm me-2"></span>
                {{ savingEdit ? 'Saving...' : 'Save Changes' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- Delete Confirmation Modal -->
    <div class="modal-overlay" *ngIf="showDeleteModal" (click)="cancelDelete()">
      <div class="modal-content show" (click)="$event.stopPropagation()">
        <div class="modal-header">
          <h5><i class="fas fa-exclamation-triangle text-warning me-2"></i>Confirm Delete</h5>
          <button class="btn-close" type="button" (click)="cancelDelete()">×</button>
        </div>
        <div class="modal-body" *ngIf="aircraftToDelete">
          <p>Are you sure you want to delete this aircraft?</p>
          <div class="aircraft-summary">
            <strong>{{ aircraftToDelete.aircraftCode }}</strong><br>
            {{ aircraftToDelete.manufacturer }} {{ aircraftToDelete.model }}<br>
            <small>Capacity: {{ aircraftToDelete.capacity }} passengers</small>
          </div>
          <div class="alert alert-warning">
            <i class="fas fa-exclamation-triangle"></i>
            This action cannot be undone. The aircraft will be permanently removed from the system.
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" (click)="cancelDelete()">Cancel</button>
            <button type="button" class="btn btn-danger" (click)="deleteAircraft()">
              <i class="fas fa-trash me-2"></i>Delete Aircraft
            </button>
          </div>
        </div>
      </div>
    </div>
  `,
  styleUrl: './aircraft-management.component.scss'
})
export class AircraftManagementComponent implements OnInit {
  aircraftList: Aircraft[] = [];
  aircraft: Aircraft[] = [];
  loading = false;
  isSubmitting = false;
  showCreateForm = false;
  showEditModal = false;
  showDeleteModal = false;
  editModel: any = null;
  savingEdit = false;
  statusMenuFor: number | null = null;
  updatingStatus = false;
  deletingAircraft: number | null = null;
  deletingId: number | null = null;
  aircraftToDelete: Aircraft | null = null;
  currentYear = new Date().getFullYear();
  selectedManufacturerConfig: ManufacturerSeatConfig | null = null;

  // Expose enum to template
  AircraftStatus = AircraftStatus;

  aircraftForm: FormGroup;

  manufacturers: string[] = [];
  manufacturerConfigs: ManufacturerSeatConfig[] = [];

  constructor(
    private aircraftService: AircraftService,
    private notificationService: NotificationService,
    private manufacturerSeatConfigService: ManufacturerSeatConfigService,
    private router: Router,
    private fb: FormBuilder
  ) {
    this.aircraftForm = this.fb.group({
      aircraftCode: ['', [Validators.required, Validators.pattern(/^[A-Z0-9-]{3,10}$/)]],
      manufacturer: ['', Validators.required],
      model: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.loadManufacturerConfigs();
    this.loadAircraft();
  }

  loadManufacturerConfigs(): void {
    this.manufacturerSeatConfigService.getAllManufacturerConfigs().subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.manufacturerConfigs = response.data;
          this.manufacturers = response.data.map(config => config.manufacturer);
        }
      },
      error: (error) => {
        console.error('Error loading manufacturer configurations:', error);
        this.notificationService.showError('Failed to load manufacturer configurations');
      }
    });
  }

  onManufacturerChange(): void {
    const selectedManufacturer = this.aircraftForm.get('manufacturer')?.value;
    if (selectedManufacturer) {
      this.selectedManufacturerConfig = this.manufacturerConfigs.find(
        config => config.manufacturer === selectedManufacturer
      ) || null;

      if (!this.selectedManufacturerConfig) {
        this.notificationService.showWarning(`No seat configuration found for ${selectedManufacturer}`);
      }
    } else {
      this.selectedManufacturerConfig = null;
    }
  }

  loadAircraft(): void {
    this.loading = true;
    this.aircraftService.getAllAircraft(0, 100).subscribe({
      next: (response) => {
        this.loading = false;
        if (response.success && response.data) {
          this.aircraftList = response.data.content || [];
          this.aircraft = this.aircraftList; // Sync both arrays

          // Debug: Log aircraft data to see actual property structure
          if (this.aircraftList.length > 0) {
            console.log('🛩️ Sample aircraft object:', this.aircraftList[0]);
            console.log('📋 Available properties:', Object.keys(this.aircraftList[0]));
          }
        } else {
          this.aircraftList = [];
          this.aircraft = [];
        }
      },
      error: (error) => {
        this.loading = false;
        console.error('Error loading aircraft:', error);
        this.aircraftList = [];
        this.aircraft = [];
        this.notificationService.showError('Failed to load aircraft');
      }
    });
  }

  // Emergency data recovery method
  recoverData(): void {
    this.loading = true;
    this.notificationService.showInfo('Attempting data recovery...');

    this.aircraftService.recoverAircraftData().subscribe({
      next: (recoveredAircraft) => {
        this.loading = false;
        if (recoveredAircraft.length > 0) {
          this.aircraftList = recoveredAircraft;
          this.aircraft = this.aircraftList;
          this.notificationService.showSuccess(`Successfully recovered ${recoveredAircraft.length} aircraft!`);
        } else {
          this.notificationService.showError('No aircraft data could be recovered from any endpoint.');
        }
      },
      error: (error) => {
        this.loading = false;
        console.error('Data recovery failed:', error);
        this.notificationService.showError('Data recovery failed. Please check your connection and try again.');
      }
    });
  }

  toggleCreate(): void {
    this.showCreateForm = !this.showCreateForm;
    if (this.showCreateForm) {
      this.aircraftForm.reset();
      this.selectedManufacturerConfig = null;
    }
  }

  cancelCreate(): void {
    this.showCreateForm = false;
    this.aircraftForm.reset();
    this.selectedManufacturerConfig = null;
  }

  onSubmit(): void {
    if (this.aircraftForm.valid && !this.isSubmitting && this.selectedManufacturerConfig) {
      this.isSubmitting = true;
      const aircraftData = {
        aircraftCode: this.aircraftForm.value.aircraftCode,
        manufacturer: this.aircraftForm.value.manufacturer,
        model: this.aircraftForm.value.model,
        capacity: this.selectedManufacturerConfig.totalCapacity,
        status: AircraftStatus.ACTIVE,
        economySeats: this.selectedManufacturerConfig.economySeats,
        businessSeats: this.selectedManufacturerConfig.businessSeats,
        firstClassSeats: this.selectedManufacturerConfig.firstClassSeats
      };

      this.aircraftService.createAircraft(aircraftData).subscribe({
        next: (response) => {
          this.isSubmitting = false;
          if (response.success) {
            this.notificationService.showSuccess('Aircraft created successfully with backend seat configuration');
            this.loadAircraft();
            this.cancelCreate();
          } else {
            this.notificationService.showError(response.message || 'Failed to create aircraft');
          }
        },
        error: (error) => {
          this.isSubmitting = false;
          console.error('Error creating aircraft:', error);
          this.notificationService.showError('Failed to create aircraft');
        }
      });
    }
  }

  reload(): void {
    this.loadAircraft();
    this.notificationService.showSuccess('Aircraft data refreshed');
  }

  // COMPLETELY FIXED deletion method - ensures proper refresh after deletion
  deleteAircraft(): void {
    if (!this.aircraftToDelete) return;

    const aircraftId = this.aircraftToDelete.aircraftId;
    const aircraftCode = this.aircraftToDelete.aircraftCode;
    this.deletingAircraft = aircraftId;

    this.aircraftService.deleteAircraft(aircraftId).subscribe({
      next: (response) => {
        // Reset deletion state immediately
        this.deletingAircraft = null;
        this.showDeleteModal = false;
        this.aircraftToDelete = null;

        if (response.success) {
          // Immediately update the UI by removing from local array
          this.aircraftList = this.aircraftList.filter(a => a.aircraftId !== aircraftId);
          this.aircraft = this.aircraftList;

          // Show success message
          this.notificationService.showSuccess(`Aircraft ${aircraftCode} deleted successfully`);

          // Force a complete reload to ensure backend consistency
          this.loadAircraft();
        } else {
          this.notificationService.showError(response.message || 'Failed to delete aircraft');
          // Reload on error to ensure consistency
          this.loadAircraft();
        }
      },
      error: (error) => {
        // Reset deletion state on error
        this.deletingAircraft = null;
        this.showDeleteModal = false;
        this.aircraftToDelete = null;

        console.error('Error deleting aircraft:', error);
        this.notificationService.showError('Failed to delete aircraft');

        // Always reload on error to ensure UI consistency
        this.loadAircraft();
      }
    });
  }

  openEdit(aircraft: Aircraft): void {
    console.log('🚀 Edit button clicked for aircraft:', aircraft.aircraftCode);
    this.editModel = {
      ...aircraft,
      economySeats: aircraft.economySeats || 0,
      businessSeats: aircraft.businessSeats || 0,
      firstClassSeats: aircraft.firstClassSeats || 0
    };
    this.showEditModal = true;
    this.statusMenuFor = null;
  }

  closeEdit(): void {
    if (this.savingEdit) return;
    this.showEditModal = false;
    this.editModel = null;
  }

  // Methods for edit modal seat configuration
  updateEditTotalCapacity(): void {
    if (this.editModel) {
      this.editModel.capacity = this.getEditTotalCapacity();
    }
  }

  getEditTotalCapacity(): number {
    if (!this.editModel) return 0;
    const economy = parseInt(this.editModel.economySeats) || 0;
    const business = parseInt(this.editModel.businessSeats) || 0;
    const firstClass = parseInt(this.editModel.firstClassSeats) || 0;
    return economy + business + firstClass;
  }

  getEditSeatPercent(count: number | undefined | null): number {
    const total = this.getEditTotalCapacity();
    if (!count || total === 0) return 0;
    return Math.round((count / total) * 100);
  }

  saveAircraft(): void {
    if (!this.editModel || this.savingEdit) return;

    this.savingEdit = true;

    const totalCapacity = this.getEditTotalCapacity();
    const updateData = {
      aircraftCode: this.editModel.aircraftCode,
      manufacturer: this.editModel.manufacturer,
      model: this.editModel.model,
      capacity: totalCapacity,
      status: this.editModel.status,
      economySeats: parseInt(this.editModel.economySeats) || 0,
      businessSeats: parseInt(this.editModel.businessSeats) || 0,
      firstClassSeats: parseInt(this.editModel.firstClassSeats) || 0
    };

    this.aircraftService.updateAircraft(this.editModel.aircraftId, updateData).subscribe({
      next: (response) => {
        this.savingEdit = false;
        if (response.success && response.data) {
          // Update local list without full reload
          const idx = this.aircraftList.findIndex(a => a.aircraftId === this.editModel.aircraftId);
          if (idx !== -1) {
            this.aircraftList[idx] = { ...this.aircraftList[idx], ...response.data };
          }
          this.notificationService.showSuccess('Aircraft updated successfully');
          this.closeEdit();
        } else {
          this.notificationService.showError(response.message || 'Failed to update aircraft');
        }
      },
      error: (error) => {
        this.savingEdit = false;
        console.error('Error updating aircraft:', error);
        this.notificationService.showError('Failed to update aircraft');
      }
    });
  }

  confirmDelete(aircraft: Aircraft): void {
    this.aircraftToDelete = aircraft;
    this.showDeleteModal = true;
    this.statusMenuFor = null;
    this.deletingId = aircraft.aircraftId;
  }

  cancelDelete(): void {
    this.showDeleteModal = false;
    this.aircraftToDelete = null;
    this.deletingId = null;
  }

  openStatusMenu(aircraft: Aircraft): void {
    this.statusMenuFor = this.statusMenuFor === aircraft.aircraftId ? null : aircraft.aircraftId;
  }

  closeStatusMenu(): void {
    this.statusMenuFor = null;
  }

  changeStatus(aircraft: Aircraft, newStatus: string): void {
    this.updatingStatus = true;
    this.statusMenuFor = null;

    const previousStatus = aircraft.status;
    // Optimistic UI update
    aircraft.status = newStatus as AircraftStatus;

    this.aircraftService.updateAircraftStatus(aircraft.aircraftId, newStatus as AircraftStatus).subscribe({
      next: (response) => {
        this.updatingStatus = false;
        if (response.success && response.data) {
          // Merge any returned fields (e.g., updatedAt)
          const idx = this.aircraftList.findIndex(a => a.aircraftId === aircraft.aircraftId);
          if (idx !== -1) {
            this.aircraftList[idx] = { ...this.aircraftList[idx], ...response.data };
          }
          this.notificationService.showSuccess(`Aircraft status updated to ${newStatus}`);
        } else {
          // Revert optimistic change on failure
            aircraft.status = previousStatus;
          this.notificationService.showError(response.message || 'Failed to update status');
        }
      },
      error: (error) => {
        this.updatingStatus = false;
        aircraft.status = previousStatus; // revert
        console.error('Error updating status:', error);
        this.notificationService.showError('Failed to update aircraft status');
      }
    });
  }

  saveEdit(): void {
    this.saveAircraft();
  }

  navigateToCreateAircraft(): void {
    this.router.navigate(['/admin/aircraft/create']);
  }

  goBack(): void {
    this.router.navigate(['/admin/dashboard']);
  }

  getAircraftByStatus(status: AircraftStatus): Aircraft[] {
    return this.aircraftList.filter(aircraft => aircraft.status === status);
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'ACTIVE': return 'status-active';
      case 'MAINTENANCE': return 'status-maintenance';
      case 'INACTIVE': return 'status-inactive';
      default: return '';
    }
  }

  formatDate(dateString: string): string {
    return new Date(dateString).toLocaleDateString();
  }

  trackByAircraftId(index: number, aircraft: Aircraft): number {
    return aircraft.aircraftId;
  }

  // Form getters for validation
  get aircraftCode() { return this.aircraftForm.get('aircraftCode'); }
  get manufacturer() { return this.aircraftForm.get('manufacturer'); }
  get model() { return this.aircraftForm.get('model'); }
}
