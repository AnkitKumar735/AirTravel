import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../../core/services/auth.service';
import { NotificationService } from '../../../core/services/notification.service';
import { LoadingService } from '../../../core/services/loading.service';
import { RegisterRequest, UserRole } from '../../../core/models/user.model';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="auth-container minimal">
      <h2 class="page-title">Create Your AirTravel Account</h2>
      <div class="auth-card">
        <div class="auth-header">
          <div class="logo">
            <i class="fas fa-plane text-accent"></i>
            <h1>AirTravel</h1>
          </div>
        </div>
        <form [formGroup]="registerForm" (ngSubmit)="onSubmit()" class="auth-form">
          <div class="row">
            <div class="col-md-6">
              <div class="form-group">
                <label for="firstName">First Name</label>
                <input type="text" id="firstName" formControlName="firstName" class="form-control" placeholder="First name" [class.is-invalid]="firstName?.invalid && firstName?.touched">
                <div *ngIf="firstName?.invalid && firstName?.touched" class="invalid-feedback">
                  <small *ngIf="firstName?.errors?.['required']">First name is required</small>
                  <small *ngIf="firstName?.errors?.['minlength']">Min 2 characters</small>
                  <small *ngIf="firstName?.errors?.['pattern']">Letters only</small>
                </div>
              </div>
            </div>
            <div class="col-md-6">
              <div class="form-group">
                <label for="lastName">Last Name</label>
                <input type="text" id="lastName" formControlName="lastName" class="form-control" placeholder="Last name" [class.is-invalid]="lastName?.invalid && lastName?.touched">
                <div *ngIf="lastName?.invalid && lastName?.touched" class="invalid-feedback">
                  <small *ngIf="lastName?.errors?.['required']">Last name is required</small>
                  <small *ngIf="lastName?.errors?.['minlength']">Min 2 characters</small>
                  <small *ngIf="lastName?.errors?.['pattern']">Letters only</small>
                </div>
              </div>
            </div>
          </div>
          <div class="form-group">
            <label for="email">Email Address</label>
            <div class="input-group">
              <span class="input-icon"><i class="fas fa-envelope"></i></span>
              <input type="email" id="email" formControlName="email" class="form-control" placeholder="you@example.com" [class.is-invalid]="email?.invalid && email?.touched">
            </div>
            <div *ngIf="email?.invalid && email?.touched" class="invalid-feedback">
              <small *ngIf="email?.errors?.['required']">Email is required</small>
              <small *ngIf="email?.errors?.['email']">Enter a valid email</small>
            </div>
          </div>
          <div class="form-group">
            <label for="phone">Phone Number (Optional)</label>
            <div class="phone-wrapper" [ngClass]="{'invalid': phone?.invalid && phone?.touched}">
              <div class="country-box" aria-hidden="true" title="Country code India">🇮🇳 +91</div>
              <input type="tel" id="phone" formControlName="phone" class="form-control phone-input" maxlength="10" placeholder="10-digit number" (input)="enforceDigitLimit($event)" [class.is-invalid]="phone?.invalid && phone?.touched">
            </div>
            <div *ngIf="phone?.invalid && phone?.touched" class="invalid-feedback">
              <small *ngIf="phone?.errors?.['pattern']">Enter valid 10-digit phone</small>
            </div>
            <small class="text-muted">Indian mobile only. +91 saved automatically.</small>
          </div>
          <div class="form-group">
            <label for="password">Password</label>
            <div class="input-group">
              <span class="input-icon"><i class="fas fa-lock"></i></span>
              <input [type]="showPassword ? 'text' : 'password'" id="password" formControlName="password" class="form-control" placeholder="Password" [class.is-invalid]="password?.invalid && password?.touched">
              <button type="button" class="password-toggle" (click)="togglePassword()"><i [class]="showPassword ? 'fas fa-eye-slash' : 'fas fa-eye'"></i></button>
            </div>
            <div *ngIf="password?.invalid && password?.touched" class="invalid-feedback">
              <small *ngIf="password?.errors?.['required']">Password required</small>
              <small *ngIf="password?.errors?.['minlength']">Min 8 chars</small>
              <small *ngIf="password?.errors?.['pattern']">Need upper, lower & number</small>
            </div>
          </div>
          <div class="form-group">
            <label for="confirmPassword">Confirm Password</label>
            <input type="password" id="confirmPassword" formControlName="confirmPassword" class="form-control" placeholder="Repeat password" [class.is-invalid]="confirmPassword?.invalid && confirmPassword?.touched">
            <div *ngIf="confirmPassword?.invalid && confirmPassword?.touched" class="invalid-feedback">
              <small *ngIf="confirmPassword?.errors?.['required']">Please confirm</small>
              <small *ngIf="confirmPassword?.errors?.['passwordMismatch']">Passwords do not match</small>
            </div>
          </div>
          <div class="form-group">
            <label for="role">Account Type</label>
            <select id="role" formControlName="role" class="form-control" [class.is-invalid]="role?.invalid && role?.touched">
              <option value="">Select account type</option>
              <option value="PASSENGER">Passenger - Book flights</option>
              <option value="ADMIN">Admin - Manage operations</option>
            </select>
            <div *ngIf="role?.invalid && role?.touched" class="invalid-feedback">
              <small>Choose account type</small>
            </div>
          </div>
          <div class="form-actions">
            <button type="submit" [disabled]="registerForm.invalid || (loading$ | async)" class="btn btn-primary btn-lg w-100 accent-btn">
              <span *ngIf="loading$ | async" class="spinner-border spinner-border-sm me-2"></span>
              {{ (loading$ | async) ? 'Creating...' : 'Create Account' }}
            </button>
          </div>
          <div class="auth-footer">
            <p>Already have an account? <a routerLink="/auth/login" class="auth-link">Sign in here</a></p>
          </div>
        </form>
      </div>
      <p class="sub-tagline">One account for booking, management and more.</p>
      <ul class="mini-feature-list">
        <li><i class="fas fa-shield-alt"></i> Secure</li>
        <li><i class="fas fa-globe"></i> Global</li>
        <li><i class="fas fa-clock"></i> 24/7</li>
      </ul>
    </div>
  `,
  styleUrls: ['./register.component.scss']
})
export class RegisterComponent {
  registerForm: FormGroup;
  showPassword = false;
  loading$;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private notificationService: NotificationService,
    private router: Router,
    private loadingService: LoadingService
  ) {
    this.registerForm = this.fb.group({
      firstName: ['', [Validators.required, Validators.minLength(2), Validators.pattern(/^[A-Za-z]+$/)]],
      lastName: ['', [Validators.required, Validators.minLength(2), Validators.pattern(/^[A-Za-z]+$/)]],
      email: ['', [Validators.required, Validators.email]],
      phone: ['', [Validators.pattern(/^[0-9]{10}$/)]],
      password: ['', [Validators.required, Validators.minLength(8), Validators.pattern(/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).+$/)]],
      confirmPassword: ['', [Validators.required]],
      role: ['', [Validators.required]]
    }, { validators: this.passwordMatchValidator });
    this.loading$ = this.loadingService.loading$;
  }

  passwordMatchValidator(group: FormGroup) {
    const password = group.get('password')?.value;
    const confirm = group.get('confirmPassword')?.value;
    if (password && confirm && password !== confirm) {
      group.get('confirmPassword')?.setErrors({ passwordMismatch: true });
    } else if (group.get('confirmPassword')?.hasError('passwordMismatch')) {
      group.get('confirmPassword')?.setErrors(null);
    }
    return null;
  }

  get firstName() { return this.registerForm.get('firstName'); }
  get lastName() { return this.registerForm.get('lastName'); }
  get email() { return this.registerForm.get('email'); }
  get phone() { return this.registerForm.get('phone'); }
  get password() { return this.registerForm.get('password'); }
  get confirmPassword() { return this.registerForm.get('confirmPassword'); }
  get role() { return this.registerForm.get('role'); }

  togglePassword() { this.showPassword = !this.showPassword; }

  enforceDigitLimit(event: Event) {
    const input = event.target as HTMLInputElement;
    input.value = input.value.replace(/[^0-9]/g, '').slice(0, 10);
    this.registerForm.get('phone')?.setValue(input.value, { emitEvent: false });
  }

  onSubmit() {
    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }

    const formValue = this.registerForm.value;
    const request: RegisterRequest = {
      firstName: formValue.firstName,
      lastName: formValue.lastName,
      email: formValue.email,
      password: formValue.password,
      role: formValue.role as UserRole,
      phone: formValue.phone,
      phoneNumber: formValue.phone // backend expects phoneNumber
    };

    this.loadingService.setLoading(true);
    this.authService.register(request).subscribe({
      next: (response) => {
        this.loadingService.setLoading(false);
        if (response.success) {
          this.notificationService.showSuccess(response.message || 'Registration successful');
          this.router.navigate(['/auth/login']);
        } else {
          this.notificationService.showError(response.message || 'Registration failed');
        }
      },
      error: (error) => {
        this.loadingService.setLoading(false);
        const msg = error.userFriendlyMessage || error.error?.message || 'Registration failed';
        this.notificationService.showError(msg);
      }
    });
  }
}
