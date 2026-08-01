import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Subject, takeUntil } from 'rxjs';
import { trigger, state, style, transition, animate } from '@angular/animations';
import { NotificationService, ToastNotification } from '../../../core/services/notification.service';

@Component({
  selector: 'app-toast-notification',
  standalone: true,
  imports: [CommonModule],
  animations: [
    trigger('slideIn', [
      transition(':enter', [
        style({ transform: 'translateX(100%)', opacity: 0 }),
        animate('300ms ease-in', style({ transform: 'translateX(0)', opacity: 1 }))
      ]),
      transition(':leave', [
        animate('300ms ease-out', style({ transform: 'translateX(100%)', opacity: 0 }))
      ])
    ])
  ],
  template: `
    <div class="toast-container" [class.show]="notifications.length > 0">
      <div
        *ngFor="let notification of notifications; trackBy: trackByFn"
        class="toast-item"
        [ngClass]="'toast-' + notification.type"
        [@slideIn]>
        <div class="toast-content">
          <div class="toast-icon">
            <i [ngClass]="getIconClass(notification.type)"></i>
          </div>
          <div class="toast-message">
            {{ notification.message }}
          </div>
          <button
            *ngIf="notification.dismissible"
            class="toast-close"
            (click)="dismissNotification(notification.id)">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="toast-progress" [style.animation-duration]="notification.duration + 'ms'"></div>
      </div>
    </div>
  `,
  styleUrl: './toast-notification.component.scss'
})
export class ToastNotificationComponent implements OnInit, OnDestroy {
  notifications: ToastNotification[] = [];
  private destroy$ = new Subject<void>();

  constructor(private notificationService: NotificationService) {}

  ngOnInit(): void {
    this.notificationService.notifications$
      .pipe(takeUntil(this.destroy$))
      .subscribe(notifications => {
        this.notifications = notifications;
      });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  dismissNotification(id: string): void {
    this.notificationService.removeNotification(id);
  }

  getIconClass(type: string): string {
    switch (type) {
      case 'success': return 'fas fa-check-circle';
      case 'error': return 'fas fa-exclamation-circle';
      case 'warning': return 'fas fa-exclamation-triangle';
      case 'info': return 'fas fa-info-circle';
      default: return 'fas fa-bell';
    }
  }

  trackByFn(index: number, item: ToastNotification): string {
    return item.id;
  }
}
