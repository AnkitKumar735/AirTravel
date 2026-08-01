import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { AuthService } from '../../../core/services/auth.service';
import { NotificationService } from '../../../core/services/notification.service';
import { LoadingService } from '../../../core/services/loading.service';
import { User } from '../../../core/models/user.model';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';
import { take } from 'rxjs/operators';

@Component({
  selector: 'app-passenger-profile',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="profile-modal-overlay" *ngIf="isVisible" (click)="onOverlayClick($event)">
      <div class="profile-modal" (click)="$event.stopPropagation()">
        <div class="modal-header">
          <h2><i class="fas fa-user me-2"></i>Profile Settings</h2>
          <button class="btn-close" (click)="closeModal()">
            <i class="fas fa-times"></i>
          </button>
        </div>

        <div class="modal-body">
          <form [formGroup]="profileForm" (ngSubmit)="onSubmit()">
            <!-- Personal Information -->
            <div class="form-section">
              <h3><i class="fas fa-id-card me-2"></i>Personal Information</h3>

              <div class="form-row">
                <div class="form-group">
                  <label for="firstName">First Name *</label>
                  <input
                    type="text"
                    id="firstName"
                    formControlName="firstName"
                    class="form-control"
                    placeholder="Enter your first name">
                  <div class="validation-error" *ngIf="profileForm.get('firstName')?.invalid && profileForm.get('firstName')?.touched">
                    <span *ngIf="profileForm.get('firstName')?.errors?.['required']">First name is required</span>
                    <span *ngIf="profileForm.get('firstName')?.errors?.['minlength']">Minimum 2 characters</span>
                    <span *ngIf="profileForm.get('firstName')?.errors?.['pattern']">Only letters allowed</span>
                  </div>
                </div>

                <div class="form-group">
                  <label for="lastName">Last Name *</label>
                  <input
                    type="text"
                    id="lastName"
                    formControlName="lastName"
                    class="form-control"
                    placeholder="Enter your last name">
                  <div class="validation-error" *ngIf="profileForm.get('lastName')?.invalid && profileForm.get('lastName')?.touched">
                    <span *ngIf="profileForm.get('lastName')?.errors?.['required']">Last name is required</span>
                    <span *ngIf="profileForm.get('lastName')?.errors?.['minlength']">Minimum 2 characters</span>
                    <span *ngIf="profileForm.get('lastName')?.errors?.['pattern']">Only letters allowed</span>
                  </div>
                </div>
              </div>

              <div class="form-group">
                <label for="email">Email Address</label>
                <input
                  type="email"
                  id="email"
                  formControlName="email"
                  class="form-control"
                  placeholder="your.email@example.com"
                  readonly>
                <small class="form-text">Email address cannot be changed for security reasons</small>
              </div>

              <div class="form-row">
                <div class="form-group">
                  <label for="phoneNumber">Phone Number</label>
                  <input
                    type="tel"
                    id="phoneNumber"
                    formControlName="phoneNumber"
                    class="form-control"
                    placeholder="+91 98765 43210">
                </div>

                <div class="form-group">
                  <label for="dateOfBirth">Date of Birth</label>
                  <input
                    type="date"
                    id="dateOfBirth"
                    formControlName="dateOfBirth"
                    class="form-control"
                    [max]="maxDate">
                </div>
              </div>

              <div class="form-group">
                <label for="nationality">Nationality</label>
                <select id="nationality" formControlName="nationality" class="form-control">
                  <option value="">Select nationality</option>
                  <option value="Indian">Indian</option>
                  <option value="American">American</option>
                  <option value="British">British</option>
                  <option value="Canadian">Canadian</option>
                  <option value="Australian">Australian</option>
                  <option value="Other">Other</option>
                </select>
              </div>
            </div>

            <!-- Address Information -->
            <div class="form-section">
              <h3><i class="fas fa-map-marker-alt me-2"></i>Address Information</h3>

              <div class="form-group">
                <label for="address">Street Address</label>
                <textarea
                  id="address"
                  formControlName="address"
                  class="form-control"
                  rows="3"
                  placeholder="Enter your complete address"></textarea>
              </div>

              <div class="form-row">
                <div class="form-group">
                  <label for="city">City</label>
                  <input
                    type="text"
                    id="city"
                    formControlName="city"
                    class="form-control"
                    placeholder="Enter your city">
                </div>

                <div class="form-group">
                  <label for="state">State/Province</label>
                  <input
                    type="text"
                    id="state"
                    formControlName="state"
                    class="form-control"
                    placeholder="Enter your state">
                </div>

                <div class="form-group">
                  <label for="postalCode">Postal Code</label>
                  <input
                    type="text"
                    id="postalCode"
                    formControlName="postalCode"
                    class="form-control"
                    placeholder="Enter postal code">
                </div>
              </div>

              <div class="form-group">
                <label for="country">Country</label>
                <select id="country" formControlName="country" class="form-control">
                  <option value="">Select country</option>
                  <option value="India">India</option>
                  <option value="United States">United States</option>
                  <option value="United Kingdom">United Kingdom</option>
                  <option value="Canada">Canada</option>
                  <option value="Australia">Australia</option>
                  <option value="Other">Other</option>
                </select>
              </div>
            </div>

            <!-- Travel Preferences -->
            <div class="form-section">
              <h3><i class="fas fa-plane me-2"></i>Travel Preferences</h3>

              <div class="form-row">
                <div class="form-group">
                  <label for="preferredClass">Preferred Travel Class</label>
                  <select id="preferredClass" formControlName="preferredClass" class="form-control">
                    <option value="ECONOMY">Economy</option>
                    <option value="BUSINESS">Business</option>
                    <option value="FIRST_CLASS">First Class</option>
                  </select>
                </div>

                <div class="form-group">
                  <label for="preferredSeat">Preferred Seat</label>
                  <select id="preferredSeat" formControlName="preferredSeat" class="form-control">
                    <option value="">No preference</option>
                    <option value="WINDOW">Window</option>
                    <option value="AISLE">Aisle</option>
                    <option value="MIDDLE">Middle</option>
                  </select>
                </div>
              </div>

              <div class="form-group">
                <label>Special Requirements</label>
                <div class="checkbox-group">
                  <label class="checkbox-label">
                    <input type="checkbox" formControlName="wheelchairAssistance">
                    <span class="checkmark"></span>
                    Wheelchair assistance
                  </label>
                  <label class="checkbox-label">
                    <input type="checkbox" formControlName="specialMeals">
                    <span class="checkmark"></span>
                    Special meals
                  </label>
                  <label class="checkbox-label">
                    <input type="checkbox" formControlName="extraLegroom">
                    <span class="checkmark"></span>
                    Extra legroom
                  </label>
                </div>
              </div>
            </div>
          </form>
        </div>

        <div class="modal-footer">
          <button type="button" class="btn btn-secondary" (click)="closeModal()">
            <i class="fas fa-times me-2"></i>Cancel
          </button>
          <button
            type="submit"
            class="btn btn-primary"
            (click)="onSubmit()"
            [disabled]="!profileForm.valid || loading">
            <span *ngIf="loading" class="spinner-border spinner-border-sm me-2"></span>
            <i *ngIf="!loading" class="fas fa-save me-2"></i>
            {{ loading ? 'Saving...' : 'Save Changes' }}
          </button>
        </div>
      </div>
    </div>
  `,
  styleUrl: './passenger-profile.component.scss'
})
export class PassengerProfileComponent implements OnInit {
  profileForm: FormGroup;
  currentUser: User | null = null;
  loading = false;
  isVisible = false;
  maxDate: string;
  private profileFetchAttempted = false; // prevents repeated backend fetch calls

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private notificationService: NotificationService,
    private loadingService: LoadingService,
    private http: HttpClient
  ) {
    // Set max date to 18 years ago
    const eighteenYearsAgo = new Date();
    eighteenYearsAgo.setFullYear(eighteenYearsAgo.getFullYear() - 18);
    this.maxDate = eighteenYearsAgo.toISOString().split('T')[0];

    this.profileForm = this.fb.group({
      firstName: ['', [Validators.required, Validators.minLength(2), Validators.pattern(/^[A-Za-z]+$/)]],
      lastName: ['', [Validators.required, Validators.minLength(2), Validators.pattern(/^[A-Za-z]+$/)]],
      email: ['', [Validators.required, Validators.email]],
      phoneNumber: ['', [Validators.pattern(/^[\+]?[1-9][\d]{0,15}$/)]],
      dateOfBirth: [''],
      nationality: [''],
      address: [''],
      city: [''],
      state: [''],
      postalCode: [''],
      country: [''],
      preferredClass: ['ECONOMY'],
      preferredSeat: [''],
      wheelchairAssistance: [false],
      specialMeals: [false],
      extraLegroom: [false]
    });
  }

  ngOnInit(): void {
    this.loadUserData();
  }

  showModal(): void {
    this.isVisible = true;
    this.loadUserData();
  }

  closeModal(): void {
    this.isVisible = false;
  }

  onOverlayClick(event: Event): void {
    if (event.target === event.currentTarget) {
      this.closeModal();
    }
  }

  loadUserData(): void {
    this.authService.currentUser$.pipe(take(1)).subscribe((user: any) => {
      if (!user) {
        return; // nothing to patch yet
      }
      this.currentUser = user;
      const safeFirst = (user.firstName ?? '').toString();
      const safeLast = (user.lastName ?? '').toString();
      this.profileForm.patchValue({
        firstName: safeFirst,
        lastName: safeLast,
        email: user.email || '',
        phoneNumber: user.phoneNumber || user.phone || '',
        dateOfBirth: user.dateOfBirth || '',
        nationality: user.nationality || '',
        address: user.address || '',
        city: user.city || '',
        state: user.state || '',
        postalCode: user.postalCode || '',
        country: user.country || '',
        preferredClass: user.preferredClass || 'ECONOMY',
        preferredSeat: user.preferredSeat || '',
        wheelchairAssistance: user.wheelchairAssistance || false,
        specialMeals: user.specialMeals || false,
        extraLegroom: user.extraLegroom || false
      });

      // Only attempt backend fetch once, and only if first OR last name missing
      if (!this.profileFetchAttempted && (!!this.authService.getToken()) && (!safeFirst || !safeLast)) {
        this.profileFetchAttempted = true;
        this.authService.getProfile().pipe(take(1)).subscribe({
          next: (fresh) => {
            if (!fresh) return; // defensive guard
            this.currentUser = fresh;
            this.profileForm.patchValue({
              firstName: fresh.firstName || safeFirst || '',
              lastName: fresh.lastName || safeLast || ''
            });
          },
          error: () => { /* silently ignore to avoid triggering logout via global interceptor */ }
        });
      }
    });
  }

  onSubmit(): void {
    if (this.profileForm.valid) {
      this.loading = true;

      const updateData = {
        ...this.profileForm.value,
        id: this.currentUser?.id
      };

      // Remove email from update data as it should not be changed
      delete updateData.email;

      console.log('Updating profile with data:', updateData);

      // Try multiple endpoints for profile update
      const updateEndpoints = [
        `${environment.authService}/profile`,
        `${environment.apiUrl}/auth/profile`,
        `${environment.apiUrl}/users/profile`
      ];

      this.tryUpdateProfile(updateEndpoints, updateData, 0);
    } else {
      this.notificationService.showError('Please fill in all required fields correctly');
      this.markFormGroupTouched();
    }
  }

  private tryUpdateProfile(endpoints: string[], updateData: any, index: number): void {
    if (index >= endpoints.length) {
      this.loading = false;
      this.notificationService.showError('Failed to update profile. Please try again later.');
      return;
    }

    const endpoint = endpoints[index];
    console.log(`Trying profile update endpoint ${index + 1}/${endpoints.length}: ${endpoint}`);

    this.http.put<any>(endpoint, updateData).subscribe({
      next: (response: any) => {
        console.log('Profile update response:', response);
        this.loading = false;
        this.notificationService.showSuccess('Profile updated successfully!');

        // Update the current user in auth service
        this.authService.updateCurrentUser({ ...this.currentUser, ...updateData });

        this.closeModal();
      },
      error: (error: any) => {
        console.warn(`Profile update failed for ${endpoint}:`, error);

        if (error.status === 400 && error.error?.message) {
          this.loading = false;
          this.notificationService.showError(error.error.message);
        } else {
          // Try next endpoint
          this.tryUpdateProfile(endpoints, updateData, index + 1);
        }
      }
    });
  }

  private markFormGroupTouched(): void {
    Object.keys(this.profileForm.controls).forEach(key => {
      const control = this.profileForm.get(key);
      control?.markAsTouched();
    });
  }
}
