import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../../core/services/auth.service';
import { NotificationService } from '../../../core/services/notification.service';
import { LoadingService } from '../../../core/services/loading.service';
import { LoginRequest } from '../../../core/models/user.model';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="auth-container minimal">
      <h2 class="page-title">Experience Premium Air Travel</h2>
      <div class="auth-card">
        <div class="auth-header">
          <div class="logo">
            <i class="fas fa-plane text-accent"></i>
            <h1>AirTravel</h1>
          </div>
          <h2 class="welcome">Sign In</h2>
        </div>

        <form [formGroup]="loginForm" (ngSubmit)="onSubmit()" class="auth-form">
          <!-- email field -->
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
          <!-- password field -->
          <div class="form-group">
            <label for="password">Password</label>
            <div class="input-group">
              <span class="input-icon"><i class="fas fa-lock"></i></span>
              <input [type]="showPassword ? 'text' : 'password'" id="password" formControlName="password" class="form-control" placeholder="••••••••" [class.is-invalid]="password?.invalid && password?.touched">
              <button type="button" class="password-toggle" (click)="togglePassword()">
                <i [class]="showPassword ? 'fas fa-eye-slash' : 'fas fa-eye'"></i>
              </button>
            </div>
            <div *ngIf="password?.invalid && password?.touched" class="invalid-feedback">
              <small *ngIf="password?.errors?.['required']">Password is required</small>
              <small *ngIf="password?.errors?.['minlength']">Min 6 characters</small>
            </div>
          </div>
          <!-- submit -->
          <div class="form-actions">
            <button type="submit" [disabled]="loginForm.invalid || (loading$ | async)" class="btn btn-primary btn-lg w-100 accent-btn">
              <span *ngIf="loading$ | async" class="spinner-border spinner-border-sm me-2"></span>
              {{ (loading$ | async) ? 'Signing In...' : 'Sign In' }}
            </button>
          </div>
          <div class="auth-footer">
            <p>New here? <a routerLink="/auth/register" class="auth-link">Create an account</a></p>
          </div>
        </form>
      </div>
      <p class="sub-tagline">Manage flights, bookings and operations seamlessly.</p>
      <ul class="mini-feature-list">
        <li><i class="fas fa-shield-alt"></i> Secure authentication</li>
        <li><i class="fas fa-globe"></i> Global routing</li>
        <li><i class="fas fa-clock"></i> 24/7 reliability</li>
      </ul>
    </div>
  `,
  styleUrl: './login.component.scss'
})
export class LoginComponent {
  loginForm: FormGroup;
  showPassword = false;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private notificationService: NotificationService,
    private loadingService: LoadingService,
    private router: Router
  ) {
    this.loginForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]]
    });
  }

  get loading$() {
    return this.loadingService.loading$;
  }

  get email() { return this.loginForm.get('email'); }
  get password() { return this.loginForm.get('password'); }

  onSubmit(): void {
    if (this.loginForm.valid) {
      const loginRequest: LoginRequest = {
        email: this.loginForm.value.email,
        password: this.loginForm.value.password
      };

      this.authService.login(loginRequest).subscribe({
        next: (response: any) => {
          this.notificationService.showSuccess('Login successful!');
          // Navigation will be handled by the auth service
        },
        error: (error: any) => {
          console.log('Login error details:', error);

          // Handle CORS error (status 0) - but login may have succeeded
          if (error.status === 0) {
            this.notificationService.showWarning(
              'Login may have succeeded despite connection error. If you can access the dashboard, the login was successful.'
            );
          } else if (error.status === 401) {
            this.notificationService.showError('Invalid email or password. Please try again.');
          } else {
            const errorMessage = error.error?.message || 'Login failed. Please try again.';
            this.notificationService.showError(errorMessage);
          }
        }
      });
    }
  }

  togglePassword(): void {
    this.showPassword = !this.showPassword;
  }

  // Keeping these methods in case future quick-login/testing UI is reintroduced.
  loginAsAdmin(): void {
    this.loginForm.patchValue({
      email: 'admin@example.com',
      password: 'Strong@123'
    });
    this.onSubmit();
  }

  loginAsPassenger(): void {
    this.loginForm.patchValue({
      email: 'passenger@example.com',
      password: 'Strong@123'
    });
    this.onSubmit();
  }
}
