import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AircraftService, CreateAircraftRequest } from '../../../core/services/aircraft.service';
import { NotificationService } from '../../../core/services/notification.service';
import { ManufacturerSeatConfigService, ManufacturerSeatConfig } from '../../../core/services/manufacturer-seat-config.service';
import { Aircraft, AircraftStatus } from '../../../core/models/common.model';

@Component({
  selector: 'app-create-aircraft',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="create-aircraft-container">
      <div class="container">
        <!-- Page Header -->
        <div class="page-header">
          <div class="header-content">
            <h1>Add New Aircraft</h1>
            <p>Register a new aircraft to the fleet with manufacturer-specific seat configuration</p>
          </div>
          <div class="header-actions">
            <button class="btn btn-outline-secondary" (click)="goBack()">
              <i class="fas fa-arrow-left me-2"></i>Back to Aircraft Management
            </button>
          </div>
        </div>

        <!-- Aircraft Creation Form -->
        <div class="form-card">
          <form [formGroup]="aircraftForm" (ngSubmit)="onSubmit()" class="aircraft-form">
            <!-- Aircraft Information Section -->
            <div class="form-section">
              <h3>Aircraft Information</h3>
              <div class="form-row">
                <div class="form-group">
                  <label for="aircraftCode">Aircraft Code *</label>
                  <input
                    type="text"
                    id="aircraftCode"
                    formControlName="aircraftCode"
                    class="form-control"
                    placeholder="e.g., AI001"
                    [class.is-invalid]="aircraftCode?.invalid && aircraftCode?.touched">
                  <div *ngIf="aircraftCode?.invalid && aircraftCode?.touched" class="invalid-feedback">
                    <small *ngIf="aircraftCode?.errors?.['required']">Aircraft code is required</small>
                    <small *ngIf="aircraftCode?.errors?.['pattern']">Please enter a valid aircraft code</small>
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
              </div>

              <div class="form-row">
                <div class="form-group">
                  <label for="model">Aircraft Model *</label>
                  <input
                    type="text"
                    id="model"
                    formControlName="model"
                    class="form-control"
                    placeholder="e.g., Boeing 737-800"
                    [class.is-invalid]="model?.invalid && model?.touched">
                  <div *ngIf="model?.invalid && model?.touched" class="invalid-feedback">
                    <small>Aircraft model is required</small>
                  </div>
                </div>

                <div class="form-group">
                  <label for="status">Aircraft Status *</label>
                  <select
                    id="status"
                    formControlName="status"
                    class="form-control"
                    [class.is-invalid]="status?.invalid && status?.touched">
                    <option value="">Select Status</option>
                    <option value="ACTIVE">Active</option>
                    <option value="MAINTENANCE">Under Maintenance</option>
                    <option value="INACTIVE">Inactive</option>
                  </select>
                  <div *ngIf="status?.invalid && status?.touched" class="invalid-feedback">
                    <small>Please select aircraft status</small>
                  </div>
                </div>
              </div>
            </div>

            <!-- Fixed Seating Configuration Section -->
            <div class="form-section" *ngIf="selectedManufacturerConfig">
              <h3>Fixed Seat Configuration</h3>
              <div class="alert alert-info mb-3">
                <i class="fas fa-info-circle me-2"></i>
                <strong>Important:</strong> Seat configuration is automatically assigned based on the manufacturer and cannot be modified. This ensures standardization across all aircraft of the same manufacturer.
              </div>

              <div class="seat-config-display" *ngIf="selectedManufacturerConfig">
                <div class="config-header">
                  <h4>{{ selectedManufacturerConfig.manufacturer }} Standard Configuration</h4>
                </div>

                <div class="seat-classes">
                  <div class="seat-class-card economy">
                    <div class="seat-icon">
                      <i class="fas fa-chair"></i>
                    </div>
                    <div class="seat-info">
                      <div class="class-line"><h5>Economy Class</h5><span class="desc">- Standard economy seating</span></div>
                      <div class="metrics-row">
                        <p class="seat-count">{{ selectedManufacturerConfig.economySeats }} seats</p>
                        <span class="percent-badge" *ngIf="selectedManufacturerConfig.totalCapacity">{{ getSeatPercent(selectedManufacturerConfig.economySeats) }}%</span>
                      </div>
                    </div>
                  </div>

                  <div class="seat-class-card business" *ngIf="selectedManufacturerConfig.businessSeats">
                    <div class="seat-icon">
                      <i class="fas fa-chair"></i>
                    </div>
                    <div class="seat-info">
                      <div class="class-line"><h5>Business Class</h5><span class="desc">- Premium business seating</span></div>
                      <div class="metrics-row">
                        <p class="seat-count">{{ selectedManufacturerConfig.businessSeats }} seats</p>
                        <span class="percent-badge" *ngIf="selectedManufacturerConfig.totalCapacity">{{ getSeatPercent(selectedManufacturerConfig.businessSeats) }}%</span>
                      </div>
                    </div>
                  </div>

                  <div class="seat-class-card first" *ngIf="selectedManufacturerConfig.firstClassSeats">
                    <div class="seat-icon">
                      <i class="fas fa-chair"></i>
                    </div>
                    <div class="seat-info">
                      <div class="class-line"><h5>First Class</h5><span class="desc">- Luxury first class seating</span></div>
                      <div class="metrics-row">
                        <p class="seat-count">{{ selectedManufacturerConfig.firstClassSeats }} seats</p>
                        <span class="percent-badge" *ngIf="selectedManufacturerConfig.totalCapacity">{{ getSeatPercent(selectedManufacturerConfig.firstClassSeats) }}%</span>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- Seat distribution visualization (legend removed; percentages shown in cards) -->
                <div class="seat-distribution" *ngIf="selectedManufacturerConfig.totalCapacity">
                  <div class="distribution-bar" [attr.data-total]="selectedManufacturerConfig.totalCapacity">
                    <div class="segment economy" *ngIf="selectedManufacturerConfig.economySeats" [style.flex]="selectedManufacturerConfig.economySeats"></div>
                    <div class="segment business" *ngIf="selectedManufacturerConfig.businessSeats" [style.flex]="selectedManufacturerConfig.businessSeats"></div>
                    <div class="segment first" *ngIf="selectedManufacturerConfig.firstClassSeats" [style.flex]="selectedManufacturerConfig.firstClassSeats"></div>
                  </div>
                </div>

                <div class="total-capacity">
                  <div class="capacity-card compact" *ngIf="selectedManufacturerConfig.totalCapacity">
                    <div class="capacity-main">
                      <span class="capacity-icon"><i class="fas fa-users"></i></span>
                      <span class="capacity-value">{{ selectedManufacturerConfig.totalCapacity }}</span>
                      <span class="capacity-label-single">Total Seats</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- Manufacturer Selection Prompt -->
            <div class="form-section" *ngIf="!selectedManufacturerConfig && aircraftForm.get('manufacturer')?.value">
              <div class="alert alert-warning">
                <i class="fas fa-exclamation-triangle me-2"></i>
                <strong>Notice:</strong> No standard configuration found for the selected manufacturer. Please select a different manufacturer from the available options.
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
                [disabled]="!aircraftForm.valid || isSubmitting || !selectedManufacturerConfig"
                class="btn btn-success">
                <span *ngIf="isSubmitting" class="spinner-border spinner-border-sm me-2"></span>
                <i *ngIf="!isSubmitting" class="fas fa-plus me-2"></i>
                {{ isSubmitting ? 'Adding Aircraft...' : 'Add Aircraft' }}
              </button>
            </div>
          </form>
        </div>

        <!-- Form Preview -->
        <div class="preview-card" *ngIf="aircraftForm.valid && selectedManufacturerConfig">
          <h3>Aircraft Preview</h3>
          <div class="preview-content">
            <div class="preview-row">
              <span class="label">Code:</span>
              <span class="value">{{ aircraftForm.get('aircraftCode')?.value }}</span>
            </div>
            <div class="preview-row">
              <span class="label">Aircraft:</span>
              <span class="value">{{ aircraftForm.get('manufacturer')?.value }} {{ aircraftForm.get('model')?.value }}</span>
            </div>
            <div class="preview-row">
              <span class="label">Status:</span>
              <span class="value">{{ aircraftForm.get('status')?.value }}</span>
            </div>
            <div class="preview-row">
              <span class="label">Total Capacity:</span>
              <span class="value">{{ selectedManufacturerConfig.totalCapacity }} passengers</span>
            </div>
            <div class="preview-row">
              <span class="label">Seat Layout:</span>
              <span class="value">
                Economy: {{ selectedManufacturerConfig.economySeats }},
                Business: {{ selectedManufacturerConfig.businessSeats }},
                First: {{ selectedManufacturerConfig.firstClassSeats }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  styleUrl: './create-aircraft.component.scss'
})
export class CreateAircraftComponent implements OnInit {
  aircraftForm: FormGroup;
  isSubmitting = false;
  selectedManufacturerConfig: ManufacturerSeatConfig | null = null;
  manufacturers: string[] = [];
  manufacturerConfigs: ManufacturerSeatConfig[] = [];

  constructor(
    private fb: FormBuilder,
    private aircraftService: AircraftService,
    private notificationService: NotificationService,
    private manufacturerSeatConfigService: ManufacturerSeatConfigService,
    private router: Router
  ) {
    this.aircraftForm = this.fb.group({
      aircraftCode: ['', [Validators.required, Validators.pattern(/^[A-Za-z0-9-]+$/)]],
      manufacturer: ['', Validators.required],
      model: ['', Validators.required],
      status: ['ACTIVE', Validators.required]
    });
  }

  ngOnInit(): void {
    this.loadManufacturerConfigs();
    this.aircraftForm.patchValue({ status: 'ACTIVE' });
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
        this.notificationService.showWarning(`No standard configuration available for ${selectedManufacturer}. Please contact admin to add this manufacturer.`);
      }
    } else {
      this.selectedManufacturerConfig = null;
    }
  }

  onSubmit(): void {
    if (this.aircraftForm.valid && !this.isSubmitting && this.selectedManufacturerConfig) {
      this.isSubmitting = true;

      // Create aircraft with backend manufacturer-based configuration
      const aircraftData: CreateAircraftRequest = {
        aircraftCode: this.aircraftForm.value.aircraftCode,
        manufacturer: this.aircraftForm.value.manufacturer,
        model: this.aircraftForm.value.model,
        status: this.aircraftForm.value.status as AircraftStatus,
        capacity: this.selectedManufacturerConfig.totalCapacity,
        economySeats: this.selectedManufacturerConfig.economySeats,
        businessSeats: this.selectedManufacturerConfig.businessSeats,
        firstClassSeats: this.selectedManufacturerConfig.firstClassSeats
      };

      this.aircraftService.createAircraft(aircraftData).subscribe({
        next: (response) => {
          this.isSubmitting = false;
          if (response.success) {
            this.notificationService.showSuccess(
              `Aircraft created successfully with ${this.selectedManufacturerConfig!.manufacturer} backend seat configuration!`
            );
            this.router.navigate(['/admin/aircraft']);
          } else {
            this.notificationService.showError(response.message || 'Failed to create aircraft');
          }
        },
        error: (error) => {
          this.isSubmitting = false;
          console.error('Error creating aircraft:', error);
          this.notificationService.showError('Error creating aircraft. Please try again.');
        }
      });
    } else if (!this.selectedManufacturerConfig) {
      this.notificationService.showError('Please select a manufacturer with a valid seat configuration.');
    }
  }

  resetForm(): void {
    this.aircraftForm.reset();
    this.aircraftForm.patchValue({ status: 'ACTIVE' });
    this.selectedManufacturerConfig = null;
    this.notificationService.showInfo('Form has been reset');
  }

  goBack(): void {
    this.router.navigate(['/admin/aircraft']);
  }

  // Form getters for validation
  get aircraftCode() { return this.aircraftForm.get('aircraftCode'); }
  get manufacturer() { return this.aircraftForm.get('manufacturer'); }
  get model() { return this.aircraftForm.get('model'); }
  get status() { return this.aircraftForm.get('status'); }

  // Seat distribution helper
  getSeatPercent(count: number | undefined | null): number {
    if (!this.selectedManufacturerConfig || !count || this.selectedManufacturerConfig.totalCapacity === 0) return 0;
    return Math.round((count / this.selectedManufacturerConfig.totalCapacity) * 100);
  }
}
