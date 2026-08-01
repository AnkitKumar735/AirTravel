import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { DevAuthService } from '../../../core/services/dev-auth.service';
import { NotificationService } from '../../../core/services/notification.service';

@Component({
  selector: 'app-dev-auth',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="dev-auth-container">
      <div class="auth-card">
        <h2>🔧 Development Authentication</h2>
        <p>Quick authentication bypass for testing crew creation</p>

        <div class="auth-status">
          <div class="status-item" [class.active]="isAuthenticated">
            <i class="fas" [class.fa-check-circle]="isAuthenticated" [class.fa-times-circle]="!isAuthenticated"></i>
            <span>{{ isAuthenticated ? 'Authenticated as Admin' : 'Not Authenticated' }}</span>
          </div>
        </div>

        <div class="auth-actions">
          <button
            class="btn btn-success"
            (click)="createTestAdminSession()"
            [disabled]="isCreatingSession">
            <span *ngIf="isCreatingSession" class="spinner-border spinner-border-sm me-2"></span>
            <i *ngIf="!isCreatingSession" class="fas fa-user-shield me-2"></i>
            {{ isCreatingSession ? 'Creating Session...' : 'Create Test Admin Session' }}
          </button>

          <button
            class="btn btn-primary"
            (click)="tryBackendLogin()"
            [disabled]="isTryingLogin">
            <span *ngIf="isTryingLogin" class="spinner-border spinner-border-sm me-2"></span>
            <i *ngIf="!isTryingLogin" class="fas fa-sign-in-alt me-2"></i>
            {{ isTryingLogin ? 'Logging in...' : 'Try Backend Login' }}
          </button>

          <button
            class="btn btn-outline-secondary"
            (click)="clearSession()">
            <i class="fas fa-sign-out-alt me-2"></i>
            Clear Session
          </button>
        </div>

        <div class="navigation-actions" *ngIf="isAuthenticated">
          <h4>Quick Navigation</h4>
          <div class="nav-buttons">
            <button class="btn btn-outline-primary" (click)="goToCreateCrew()">
              <i class="fas fa-users me-2"></i>Create Crew Member
            </button>
            <button class="btn btn-outline-primary" (click)="goToCreateFlight()">
              <i class="fas fa-plane me-2"></i>Create Flight
            </button>
            <button class="btn btn-outline-primary" (click)="goToDashboard()">
              <i class="fas fa-tachometer-alt me-2"></i>Admin Dashboard
            </button>
          </div>
        </div>

        <div class="help-section">
          <h4>Help</h4>
          <p><strong>403 Forbidden Error?</strong></p>
          <ol>
            <li>Click "Create Test Admin Session" button above</li>
            <li>Navigate to create crew member page</li>
            <li>Try creating a crew member again</li>
          </ol>
          <p><small>This creates a valid admin token for testing purposes.</small></p>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .dev-auth-container {
      display: flex;
      justify-content: center;
      align-items: center;
      min-height: 80vh;
      padding: 20px;
    }

    .auth-card {
      background: white;
      border-radius: 12px;
      padding: 30px;
      box-shadow: 0 4px 12px rgba(0,0,0,0.1);
      max-width: 500px;
      width: 100%;
      text-align: center;
    }

    .auth-status {
      margin: 20px 0;
      padding: 15px;
      border-radius: 8px;
      background: #f8f9fa;
    }

    .status-item {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 10px;
      color: #dc3545;
    }

    .status-item.active {
      color: #28a745;
    }

    .auth-actions {
      display: flex;
      flex-direction: column;
      gap: 10px;
      margin: 20px 0;
    }

    .navigation-actions {
      margin-top: 30px;
      padding-top: 20px;
      border-top: 1px solid #dee2e6;
    }

    .nav-buttons {
      display: flex;
      flex-direction: column;
      gap: 10px;
      margin-top: 15px;
    }

    .help-section {
      margin-top: 30px;
      padding-top: 20px;
      border-top: 1px solid #dee2e6;
      text-align: left;
    }

    .help-section ol {
      text-align: left;
      padding-left: 20px;
    }

    .btn {
      padding: 10px 20px;
      border: none;
      border-radius: 6px;
      cursor: pointer;
      text-decoration: none;
      display: inline-flex;
      align-items: center;
      justify-content: center;
      transition: all 0.2s;
    }

    .btn:disabled {
      opacity: 0.6;
      cursor: not-allowed;
    }

    .btn-success {
      background: #28a745;
      color: white;
    }

    .btn-primary {
      background: #007bff;
      color: white;
    }

    .btn-outline-secondary {
      background: transparent;
      border: 1px solid #6c757d;
      color: #6c757d;
    }

    .btn-outline-primary {
      background: transparent;
      border: 1px solid #007bff;
      color: #007bff;
    }

    .btn:hover:not(:disabled) {
      opacity: 0.9;
      transform: translateY(-1px);
    }

    .spinner-border {
      width: 1rem;
      height: 1rem;
      border: 0.125rem solid currentColor;
      border-right-color: transparent;
      border-radius: 50%;
      animation: spinner-border 0.75s linear infinite;
    }

    @keyframes spinner-border {
      to { transform: rotate(360deg); }
    }
  `]
})
export class DevAuthComponent {
  isAuthenticated = false;
  isCreatingSession = false;
  isTryingLogin = false;

  constructor(
    private devAuthService: DevAuthService,
    private notificationService: NotificationService,
    private router: Router
  ) {
    this.checkAuthStatus();
  }

  checkAuthStatus(): void {
    this.isAuthenticated = this.devAuthService.isValidAdmin();
  }

  createTestAdminSession(): void {
    this.isCreatingSession = true;

    setTimeout(() => {
      this.devAuthService.createTestAdminSession();
      this.checkAuthStatus();
      this.isCreatingSession = false;
      this.notificationService.showSuccess('✅ Test Admin Session Created! You can now create crew members.');
    }, 1000);
  }

  tryBackendLogin(): void {
    this.isTryingLogin = true;

    this.devAuthService.loginAdmin().subscribe({
      next: (response) => {
        this.isTryingLogin = false;
        this.checkAuthStatus();
        this.notificationService.showSuccess(response.message || 'Logged in successfully!');
      },
      error: (error) => {
        this.isTryingLogin = false;
        console.error('Login failed:', error);
        this.notificationService.showError('Backend login failed, but test session created instead.');
        this.checkAuthStatus();
      }
    });
  }

  clearSession(): void {
    this.devAuthService.clearTestSession();
    this.checkAuthStatus();
    this.notificationService.showInfo('🗑️ Session cleared');
  }

  goToCreateCrew(): void {
    this.router.navigate(['/admin/crew/create']);
  }

  goToCreateFlight(): void {
    this.router.navigate(['/admin/flights/create']);
  }

  goToDashboard(): void {
    this.router.navigate(['/admin/dashboard']);
  }
}
