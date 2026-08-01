import { Component, OnInit, OnDestroy, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { PassengerNotificationService } from '../../../core/services/passenger-notification.service';
import { PassengerNotification } from '../../../core/models/notification.model';
import { Subscription, interval } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { Subject } from 'rxjs';
import { PassengerProfileComponent } from '../../../features/passenger/passenger-profile/passenger-profile.component';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive, PassengerProfileComponent],
  template: `
    <nav class="main-navbar" *ngIf="initialized">
      <!-- Only load passenger profile modal for passengers -->
      <app-passenger-profile #profileModal *ngIf="isPassenger"></app-passenger-profile>
      <div class="nav-inner">
        <div class="brand" (click)="goHome()">
          <span>AirTravel</span>
        </div>

        <!-- Passenger Links -->
        <div class="nav-links" *ngIf="isPassenger">
          <a routerLink="/passenger/dashboard" routerLinkActive="active" [routerLinkActiveOptions]="{exact:true}">
            <i class="fas fa-chart-line"></i><span>Dashboard</span>
          </a>
          <a routerLink="/passenger/search" routerLinkActive="active">
            <i class="fas fa-search"></i><span>Search Flights</span>
          </a>
          <a routerLink="/passenger/bookings" routerLinkActive="active">
            <i class="fas fa-ticket-alt"></i><span>My Bookings</span>
          </a>
        </div>

        <!-- Admin Links -->
        <div class="nav-links" *ngIf="isAdmin">
          <a routerLink="/admin/dashboard" routerLinkActive="active" [routerLinkActiveOptions]="{exact:true}">
            <i class="fas fa-chart-line"></i><span>Dashboard</span>
          </a>
          <a routerLink="/admin/flights/manage" routerLinkActive="active">
            <i class="fas fa-plane"></i><span>Flights</span>
          </a>
          <a routerLink="/admin/aircraft/manage" routerLinkActive="active">
            <i class="fas fa-plane-departure"></i><span>Aircraft</span>
          </a>
          <a routerLink="/admin/crew/manage" routerLinkActive="active">
            <i class="fas fa-users"></i><span>Crew</span>
          </a>
          <a routerLink="/admin/routes/manage" routerLinkActive="active">
            <i class="fas fa-route"></i><span>Routes</span>
          </a>
        </div>

        <!-- Public Auth Links -->
        <ng-template [ngIf]="!isPassenger && !isAdmin">
          <div class="nav-links">
            <a routerLink="/auth/login" routerLinkActive="active">
              <i class="fas fa-sign-in-alt"></i><span>Login</span>
            </a>
            <a routerLink="/auth/register" routerLinkActive="active">
              <i class="fas fa-user-plus"></i><span>Register</span>
            </a>
          </div>
        </ng-template>

        <!-- Actions -->
        <div class="nav-actions" *ngIf="isPassenger || isAdmin">
          <!-- User display: clickable profile only for passengers -->
          <div class="user-menu" *ngIf="displayName">
            <button *ngIf="isPassenger" class="btn-link" (click)="openProfile()" title="Profile">
              <i class="fas fa-user-circle"></i>
              <span class="label">{{ displayName }}</span>
            </button>
            <div *ngIf="isAdmin" class="admin-name" title="Admin">
              <i class="fas fa-user-shield"></i>
              <span class="label">{{ displayName }}</span>
            </div>
          </div>

          <!-- Notification Bell (Passenger only) -->
          <div *ngIf="isPassenger" class="notification-dropdown" [class.open]="showNotifications">
            <button class="notification-bell" (click)="toggleNotifications()" title="Notifications">
              <i class="fas fa-bell"></i>
              <span class="notification-badge" *ngIf="unreadNotificationsCount > 0">{{ unreadNotificationsCount }}</span>
            </button>
            <div class="notification-panel" *ngIf="showNotifications">
              <div class="notification-header">
                <h4>Notifications</h4>
                <div class="notification-actions">
                  <button class="btn-refresh" (click)="refreshNotifications()" [disabled]="loadingNotifications" title="Refresh">
                    <i class="fas fa-rotate" [class.fa-spin]="loadingNotifications"></i>
                  </button>
                  <button class="btn-mark-all-read" (click)="markAllAsRead()" *ngIf="unreadNotificationsCount > 0" title="Mark all as read">
                    <i class="fas fa-check-double"></i>
                  </button>
                  <button class="btn-close" (click)="showNotifications=false" title="Close">
                    <i class="fas fa-times"></i>
                  </button>
                </div>
              </div>
              <div class="notifications-list" [class.loading]="loadingNotifications">
                <div *ngIf="loadingNotifications" class="loading-state">
                  <i class="fas fa-spinner fa-spin"></i>
                  <span>Loading...</span>
                </div>
                <div *ngIf="!loadingNotifications && notifications.length === 0" class="no-notifications">
                  <i class="fas fa-bell-slash"></i>
                  <p>No notifications</p>
                </div>
                <div *ngFor="let n of notifications; trackBy: trackByNotificationId" class="notification-item" [class.unread]="!isRead(n)" (click)="openNotification(n)">
                  <div class="icon" [ngClass]="(n.type || '').toLowerCase()">
                    <i [class]="icon(n.type)"></i>
                  </div>
                  <div class="notification-content">
                    <div class="notification-title">{{ n.title }}</div>
                    <div class="notification-message" [title]="n.message">{{ n.message }}</div>
                    <div class="notification-time">{{ n.relativeTime }}</div>
                  </div>
                  <div class="status-dot" *ngIf="!isRead(n)"></div>
                </div>
              </div>
              <div class="notification-footer" *ngIf="notifications.length > 0">
                <small class="text-muted">Updated {{ lastLoaded | date:'shortTime' }}</small>
              </div>
            </div>
          </div>

          <!-- Logout -->
          <button class="btn-link" (click)="logout()" title="Logout">
            <i class="fas fa-sign-out-alt"></i>
            <span class="label">Logout</span>
          </button>
        </div>

        <button class="mobile-toggle" (click)="toggleMobile()">
          <i class="fas" [ngClass]="{'fa-bars': !mobileOpen, 'fa-times': mobileOpen}"></i>
        </button>
      </div>

      <!-- Mobile Panel -->
      <div class="mobile-panel" [class.open]="mobileOpen" *ngIf="isPassenger || isAdmin">
        <ng-container *ngIf="isPassenger">
          <a (click)="closeMobile()" routerLink="/passenger/dashboard" routerLinkActive="active">Dashboard</a>
          <a (click)="closeMobile()" routerLink="/passenger/search" routerLinkActive="active">Search Flights</a>
          <a (click)="closeMobile()" routerLink="/passenger/bookings" routerLinkActive="active">My Bookings</a>
        </ng-container>
        <ng-container *ngIf="isAdmin">
          <a (click)="closeMobile()" routerLink="/admin/dashboard" routerLinkActive="active">Dashboard</a>
          <a (click)="closeMobile()" routerLink="/admin/flights/manage" routerLinkActive="active">Flights</a>
          <a (click)="closeMobile()" routerLink="/admin/aircraft/manage" routerLinkActive="active">Aircraft</a>
          <a (click)="closeMobile()" routerLink="/admin/crew/manage" routerLinkActive="active">Crew</a>
          <a (click)="closeMobile()" routerLink="/admin/routes/manage" routerLinkActive="active">Routes</a>
        </ng-container>
        <button (click)="logout()" class="logout-btn">Logout</button>
      </div>

      <div class="notification-backdrop" *ngIf="showNotifications" (click)="showNotifications=false"></div>
    </nav>
  `,
  styleUrls: ['./navbar.component.scss']
})
export class NavbarComponent implements OnInit, OnDestroy {
  @ViewChild('profileModal') profileModal?: PassengerProfileComponent;
  isPassenger = false;
  isAdmin = false;
  initialized = false;
  mobileOpen = false;
  showNotifications = false;
  unreadNotificationsCount = 0;
  notifications: PassengerNotification[] = [];
  loadingNotifications = false;
  lastLoaded: Date | null = null;
  private authSub?: Subscription;
  private pollSub?: Subscription;
  private destroy$ = new Subject<void>();
  private READ_KEY_BASE = 'passenger_read_notification_ids';
  private currentUserId?: number; // track current user id for per-user read state
  private readIds = new Set<number>();
  private refreshSub?: Subscription; // Added
  private burstTimers: any[] = []; // Added for burst refresh scheduling
  private fastPollTimer?: any; // Added: timer to stop fast polling
  private fastPollSub?: Subscription; // Added: subscription for fast polling
  private pushSub?: Subscription; // Added: subscription for optimistic push notifications
  private relativeTimeInterval?: any; // interval handle for updating relative times
  displayName = '';

  constructor(
    private auth: AuthService,
    private router: Router,
    private passengerNotificationService: PassengerNotificationService
  ) {}

  ngOnInit(): void {
    // Removed early loadPersistedRead because user id might not yet be known
    this.authSub = this.auth.currentUser$.subscribe(user => {
      const role = user?.role?.toUpperCase() || '';
      const userId = (user as any)?.id || (user as any)?.userId;
      const changedUser = userId && userId !== this.currentUserId;
      if (changedUser) {
        this.currentUserId = userId;
        this.readIds = new Set<number>(); // reset per new user
        this.loadPersistedRead();
      } else if (!userId) {
        // If no user, clear state
        this.currentUserId = undefined;
        this.readIds.clear();
      }
      this.isPassenger = !!user && role.includes('PASSENGER');
      this.isAdmin = !!user && role.includes('ADMIN');
      this.displayName = user ? (user.firstName ? `${user.firstName}${user.lastName ? ' ' + user.lastName : ''}` : user.email) : '';
      this.initialized = true;
      if (this.isPassenger) {
        this.fetchNotifications();
        this.startPolling();
        this.startRelativeTimeUpdater();
        // Subscribe to manual refresh triggers (e.g. payment success)
        this.refreshSub = this.passengerNotificationService.refresh$
          .pipe(takeUntil(this.destroy$))
          .subscribe(() => this.handleManualRefreshBurst());
        // Subscribe to optimistic push notifications
        this.pushSub = this.passengerNotificationService.push$
          .pipe(takeUntil(this.destroy$))
          .subscribe(n => this.insertOptimisticNotification(n));
      } else {
        this.stopPolling();
        this.stopRelativeTimeUpdater();
        this.notifications = [];
        this.unreadNotificationsCount = 0;
      }
    });
  }

  ngOnDestroy(): void {
    this.authSub?.unsubscribe();
    this.stopPolling();
    this.stopFastPolling();
    this.stopRelativeTimeUpdater();
    this.destroy$.next();
    this.destroy$.complete();
    this.refreshSub?.unsubscribe(); // cleanup
    this.clearBurstTimers();
    this.pushSub?.unsubscribe();
  }

  private startPolling() {
    this.stopPolling();
    this.pollSub = interval(60000).pipe(takeUntil(this.destroy$)).subscribe(() => this.fetchNotifications(false));
  }
  private stopPolling() { this.pollSub?.unsubscribe(); this.pollSub = undefined; }

  refreshNotifications() { this.fetchNotifications(true); }

  private fetchNotifications(showSpinner: boolean = false) {
    if (showSpinner) this.loadingNotifications = true;
    this.passengerNotificationService.getRecentNotifications(15).subscribe({
      next: list => {
        this.notifications = (list || []).sort((a,b)=> new Date(b.createdAt).getTime()-new Date(a.createdAt).getTime());
        try { console.debug('[Navbar] Fetched notifications:', this.notifications.length); } catch {}
        this.refreshRelativeTimes();
        this.lastLoaded = new Date();
        this.updateUnreadCount();
      },
      error: err => {
        console.warn('[Navbar] Failed to load notifications', err);
      },
      complete: () => { this.loadingNotifications = false; }
    });
  }

  goHome() {
    if (this.isPassenger) this.router.navigate(['/passenger/dashboard']); else this.router.navigate(['/']);
  }

  toggleMobile() { this.mobileOpen = !this.mobileOpen; }
  closeMobile() { this.mobileOpen = false; }
  toggleNotifications() {
    this.showNotifications = !this.showNotifications;
    if (this.showNotifications) {
      // Auto-fetch latest notifications when opening panel
      this.fetchNotifications(true);
    }
  }
  trackByNotificationId(index: number, n: PassengerNotification) { return n.id; }

  isRead(n: PassengerNotification & { read?: boolean; status?: string }): boolean {
    return this.readIds.has(n.id) || n.read === true || n.status === 'READ';
  }
  private updateUnreadCount() {
    const before = this.unreadNotificationsCount;
    let count = this.notifications.filter(n => !this.isRead(n)).length;
    if (count === 0 && this.notifications.length > 0 && this.readIds.size === 0) {
      // Fallback: treat all as unread if we have no persisted read ids
      count = this.notifications.length;
    }
    this.unreadNotificationsCount = count;
    if (before !== this.unreadNotificationsCount) {
      try { console.debug('[Navbar] Unread count updated:', this.unreadNotificationsCount); } catch {}
    }
  }

  markAsReadInternal(n: PassengerNotification & { read?: boolean; status?: string }) {
    if (this.isRead(n)) return;
    this.readIds.add(n.id);
    (n as any).read = true; // annotate locally to avoid recount glitches
    this.persistRead();
    this.updateUnreadCount();
  }

  openNotification(n: PassengerNotification) {
    this.markAsReadInternal(n);
    // Basic navigation heuristic
    if (n.bookingId) {
      this.showNotifications = false;
      this.router.navigate(['/passenger/bookings', n.bookingId]);
    } else if (n.flightId) {
      this.showNotifications = false;
      this.router.navigate(['/passenger/bookings']);
    }
  }

  markAllAsRead() {
    this.notifications.forEach(n => { this.readIds.add(n.id); (n as any).read = true; });
    this.persistRead();
    this.updateUnreadCount();
  }

  private loadPersistedRead() {
    if (!this.currentUserId) return; // need user id for key
    const key = `${this.READ_KEY_BASE}_${this.currentUserId}`;
    try {
      const raw = localStorage.getItem(key);
      if (raw) JSON.parse(raw).forEach((id: number) => this.readIds.add(id));
    } catch {}
  }
  private persistRead() {
    if (!this.currentUserId) return;
    const key = `${this.READ_KEY_BASE}_${this.currentUserId}`;
    try { localStorage.setItem(key, JSON.stringify(Array.from(this.readIds))); } catch {}
  }

  logout() { this.auth.logout(); this.closeMobile(); }

  openProfile() {
    if (this.isPassenger) {
      this.profileModal?.showModal();
    }
  }

  icon(type: string): string {
    switch(type) {
      case 'FLIGHT_DELAYED': return 'fas fa-clock';
      case 'FLIGHT_CANCELLED': return 'fas fa-ban';
      case 'BOOKING_CONFIRMED': return 'fas fa-check-circle';
      case 'BOOKING_CANCELLED': return 'fas fa-times-circle';
      default: return 'fas fa-info-circle';
    }
  }
  relativeTime(iso: string): string {
    const dt = new Date(iso).getTime();
    const diff = Date.now() - dt;
    const sec = Math.floor(diff/1000);
    if (sec < 60) return sec + 's ago';
    const min = Math.floor(sec/60); if (min < 60) return min + 'm ago';
    const hr = Math.floor(min/60); if (hr < 24) return hr + 'h ago';
    const days = Math.floor(hr/24); return days + 'd ago';
  }

  private refreshRelativeTimes() {
    this.notifications = this.notifications.map(n => ({ ...n, relativeTime: this.relativeTime(n.createdAt) }));
  }
  private startRelativeTimeUpdater() {
    this.stopRelativeTimeUpdater();
    this.relativeTimeInterval = setInterval(() => this.refreshRelativeTimes(), 30000); // update every 30s
  }
  private stopRelativeTimeUpdater() {
    if (this.relativeTimeInterval) { clearInterval(this.relativeTimeInterval); this.relativeTimeInterval = undefined; }
  }

  private clearBurstTimers() { this.burstTimers.forEach(t => clearTimeout(t)); this.burstTimers = []; }
  private handleManualRefreshBurst() {
    // Clear any existing scheduled attempts
    this.clearBurstTimers();
    this.stopFastPolling();
    // Immediate fetch
    this.fetchNotifications(false);
    // Schedule subsequent quick pulls to catch eventual backend processing (e.g. async notification creation)
    const delays = [2000, 5000, 10000];
    delays.forEach(d => {
      const id = setTimeout(() => this.fetchNotifications(false), d);
      this.burstTimers.push(id);
    });
    // After initial burst, engage a temporary fast polling window
    this.startFastPolling();
  }

  // Insert a notification received via optimistic push channel (websocket / in-app event)
  private insertOptimisticNotification(n: PassengerNotification) {
    if (!n) return;
    if (this.notifications.some(existing => existing.id === n.id)) return;
    const enriched: PassengerNotification = { ...n, relativeTime: this.relativeTime(n.createdAt) };
    this.notifications = [enriched, ...this.notifications]
      .sort((a,b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime());
    // newly arrived notifications are unread; ensure count increments
    this.updateUnreadCount();
    this.lastLoaded = new Date();
  }

  private startFastPolling(durationMs: number = 30000, intervalMs: number = 5000) {
    // Fast polling: every 5s for 30s (default) to capture quick successive backend events
    this.stopFastPolling();
    this.fastPollSub = interval(intervalMs).pipe(takeUntil(this.destroy$)).subscribe(() => this.fetchNotifications(false));
    this.fastPollTimer = setTimeout(() => this.stopFastPolling(), durationMs);
  }
  private stopFastPolling() {
    if (this.fastPollSub) { this.fastPollSub.unsubscribe(); this.fastPollSub = undefined; }
    if (this.fastPollTimer) { clearTimeout(this.fastPollTimer); this.fastPollTimer = undefined; }
  }
}
