import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { CrewService, CreateCrewRequest } from '../../../core/services/crew.service';
import { NotificationService } from '../../../core/services/notification.service';
import { Crew, CrewStatus, CrewPosition } from '../../../core/models/common.model';

@Component({
  selector: 'app-create-crew',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="create-crew-container">
      <div class="container">
        <!-- Page Header -->
        <div class="page-header">
          <div class="header-content">
            <h1>Add New Crew Member</h1>
            <p>Register a new crew member to the team</p>
          </div>
          <div class="header-actions">
            <button class="btn btn-outline-secondary" (click)="goBack()">
              <i class="fas fa-arrow-left me-2"></i>Back to Dashboard
            </button>
          </div>
        </div>

        <!-- Crew Creation Form -->
        <div class="form-card">
          <form [formGroup]="crewForm" (ngSubmit)="onSubmit()" class="crew-form">
            <!-- Personal Information Section -->
            <div class="form-section">
              <h3>Personal Information</h3>
              <div class="form-row">
                <div class="form-group">
                  <label for="firstName">First Name *</label>
                  <input
                    type="text"
                    id="firstName"
                    formControlName="firstName"
                    class="form-control"
                    placeholder="Enter first name"
                    [class.is-invalid]="firstName?.invalid && firstName?.touched">
                  <div *ngIf="firstName?.invalid && firstName?.touched" class="invalid-feedback">
                    <small *ngIf="firstName?.errors?.['required']">First name is required</small>
                    <small *ngIf="firstName?.errors?.['minlength']">Minimum 2 characters required</small>
                  </div>
                </div>

                <div class="form-group">
                  <label for="lastName">Last Name *</label>
                  <input
                    type="text"
                    id="lastName"
                    formControlName="lastName"
                    class="form-control"
                    placeholder="Enter last name"
                    [class.is-invalid]="lastName?.invalid && lastName?.touched">
                  <div *ngIf="lastName?.invalid && lastName?.touched" class="invalid-feedback">
                    <small *ngIf="lastName?.errors?.['required']">Last name is required</small>
                    <small *ngIf="lastName?.errors?.['minlength']">Minimum 2 characters required</small>
                  </div>
                </div>
              </div>
            </div>

            <!-- Professional Information Section -->
            <div class="form-section">
              <h3>Professional Information</h3>
              <div class="form-row">
                <div class="form-group">
                  <label for="crewCode">Crew Code *</label>
                  <input
                    type="text"
                    id="crewCode"
                    formControlName="crewCode"
                    class="form-control"
                    placeholder="e.g., CREW001"
                    [class.is-invalid]="crewCode?.invalid && crewCode?.touched">
                  <div *ngIf="crewCode?.invalid && crewCode?.touched" class="invalid-feedback">
                    <small *ngIf="crewCode?.errors?.['required']">Crew code is required</small>
                    <small *ngIf="crewCode?.errors?.['pattern']">Please enter a valid crew code (A-Z0-9 4-15 chars)</small>
                  </div>
                </div>

                <div class="form-group">
                  <label for="position">Position *</label>
                  <select
                    id="position"
                    formControlName="position"
                    class="form-control"
                    [class.is-invalid]="position?.invalid && position?.touched">
                    <option value="">Select Position</option>
                    <option value="PILOT">Pilot</option>
                    <option value="CO_PILOT">Co‑Pilot</option>
                    <option value="FLIGHT_ATTENDANT">Flight Attendant</option>
                  </select>
                  <div *ngIf="position?.invalid && position?.touched" class="invalid-feedback">
                    <small>Please select a position</small>
                  </div>
                </div>
              </div>

              <div class="form-row">
                <div class="form-group">
                  <label for="status">Current Status *</label>
                  <select
                    id="status"
                    formControlName="status"
                    class="form-control"
                    [class.is-invalid]="status?.invalid && status?.touched">
                    <option value="">Select Status</option>
                    <option value="AVAILABLE">Available</option>
                    <option value="ASSIGNED">Assigned</option>
                    <option value="UNAVAILABLE">Unavailable</option>
                  </select>
                  <div *ngIf="status?.invalid && status?.touched" class="invalid-feedback">
                    <small>Please select current status</small>
                  </div>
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
                [disabled]="!crewForm.valid || isSubmitting"
                class="btn btn-success">
                <span *ngIf="isSubmitting" class="spinner-border spinner-border-sm me-2"></span>
                <i *ngIf="!isSubmitting" class="fas fa-plus me-2"></i>
                {{ isSubmitting ? 'Adding Crew Member...' : 'Add Crew Member' }}
              </button>
            </div>
          </form>
        </div>

        <!-- Form Preview -->
        <div class="preview-card" *ngIf="crewForm.valid">
          <h3>Crew Member Preview</h3>
          <div class="preview-content">
            <div class="preview-row">
              <span class="label">Name:</span>
              <span class="value">{{ crewForm.get('firstName')?.value }} {{ crewForm.get('lastName')?.value }}</span>
            </div>
            <div class="preview-row">
              <span class="label">Code:</span>
              <span class="value">{{ crewForm.get('crewCode')?.value }}</span>
            </div>
            <div class="preview-row">
              <span class="label">Position:</span>
              <span class="value">{{ getPositionLabel(crewForm.get('position')?.value) }}</span>
            </div>
            <div class="preview-row">
              <span class="label">Status:</span>
              <span class="value">{{ getStatusLabel(crewForm.get('status')?.value) }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  styleUrl: './create-crew.component.scss'
})
export class CreateCrewComponent implements OnInit {
  crewForm: FormGroup;
  isSubmitting = false;

  constructor(
    private fb: FormBuilder,
    private crewService: CrewService,
    private notificationService: NotificationService,
    private router: Router
  ) {
    this.crewForm = this.fb.group({
      firstName: ['', [Validators.required, Validators.minLength(2)]],
      lastName: ['', [Validators.required, Validators.minLength(2)]],
      crewCode: ['', [Validators.required, Validators.pattern(/^[A-Z0-9]{4,15}$/)]],
      position: ['', Validators.required],
      status: [CrewStatus.AVAILABLE, Validators.required]
    });
  }

  ngOnInit(): void {
    // Initialize form
  }

  onSubmit(): void {
    if (this.crewForm.valid && !this.isSubmitting) {
      this.isSubmitting = true;

      const crewData: CreateCrewRequest = {
        name: `${this.crewForm.value.firstName} ${this.crewForm.value.lastName}`.trim(),
        crewCode: this.crewForm.value.crewCode,
        position: this.crewForm.value.position as CrewPosition,
        status: this.crewForm.value.status as CrewStatus
      };

      this.crewService.createCrew(crewData).subscribe({
        next: (response: any) => {
          this.isSubmitting = false;
          if (response.success) {
            this.notificationService.showSuccess(response.message || 'Crew member added successfully!');
            this.router.navigate(['/admin/crew/manage']);
          } else {
            this.notificationService.showError(response.message || 'Failed to add crew member');
          }
        },
        error: () => {
          this.isSubmitting = false;
          this.notificationService.showError('Error adding crew member. Please try again.');
        }
      });
    }
  }

  resetForm(): void {
    this.crewForm.reset();
    this.crewForm.patchValue({ status: CrewStatus.AVAILABLE });
    this.notificationService.showInfo('Form has been reset');
  }

  goBack(): void {
    this.router.navigate(['/admin/dashboard']);
  }

  getPositionLabel(position: string): string {
    switch (position) {
      case 'PILOT': return 'Pilot';
      case 'CO_PILOT': return 'Co‑Pilot';
      case 'FLIGHT_ATTENDANT': return 'Flight Attendant';
      default: return position || '-';
    }
  }

  getStatusLabel(status: string): string {
    switch (status) {
      case 'AVAILABLE': return 'Available';
      case 'ASSIGNED': return 'Assigned';
      case 'UNAVAILABLE': return 'Unavailable';
      default: return status || '-';
    }
  }

  // Form getters for validation
  get firstName() { return this.crewForm.get('firstName'); }
  get lastName() { return this.crewForm.get('lastName'); }
  get crewCode() { return this.crewForm.get('crewCode'); }
  get position() { return this.crewForm.get('position'); }
  get status() { return this.crewForm.get('status'); }
}
