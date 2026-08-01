import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

export interface ToastNotification {
  id: string;
  message: string;
  type: 'success' | 'error' | 'warning' | 'info';
  duration?: number;
  dismissible?: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class NotificationService {
  private notificationsSubject = new BehaviorSubject<ToastNotification[]>([]);
  public notifications$ = this.notificationsSubject.asObservable();

  private defaultDuration = 5000; // 5 seconds
  // Track recently shown notifications (type+message) with timestamps to suppress rapid duplicates
  private recentMap: Map<string, number> = new Map();
  private duplicateSuppressWindowMs = 2000; // Within this window identical notifications are skipped

  showSuccess(message: string, duration?: number, allowDuplicate: boolean = false): void {
    this.addNotification({
      id: this.generateId(),
      message,
      type: 'success',
      duration: duration || this.defaultDuration,
      dismissible: true
    }, allowDuplicate);
  }

  showError(message: string, duration?: number, allowDuplicate: boolean = false): void {
    this.addNotification({
      id: this.generateId(),
      message,
      type: 'error',
      duration: duration || this.defaultDuration * 2, // Errors stay longer
      dismissible: true
    }, allowDuplicate);
  }

  showWarning(message: string, duration?: number, allowDuplicate: boolean = false): void {
    this.addNotification({
      id: this.generateId(),
      message,
      type: 'warning',
      duration: duration || this.defaultDuration,
      dismissible: true
    }, allowDuplicate);
  }

  showInfo(message: string, duration?: number, allowDuplicate: boolean = false): void {
    this.addNotification({
      id: this.generateId(),
      message,
      type: 'info',
      duration: duration || this.defaultDuration,
      dismissible: true
    }, allowDuplicate);
  }

  private addNotification(notification: ToastNotification, allowDuplicate = false): void {
    const key = `${notification.type}::${notification.message}`.trim();
    const now = Date.now();
    // If duplicate suppression active (default) skip if identical active or recently shown
    if (!allowDuplicate) {
      const existingActive = this.notificationsSubject.value.some(n => n.type === notification.type && n.message === notification.message);
      const lastShown = this.recentMap.get(key) || 0;
      if (existingActive || (now - lastShown) < this.duplicateSuppressWindowMs) {
        return; // Suppress duplicate popup
      }
    }
    this.recentMap.set(key, now);

    const current = this.notificationsSubject.value;
    this.notificationsSubject.next([...current, notification]);

    // Auto-remove notification after duration
    if (notification.duration && notification.duration > 0) {
      setTimeout(() => {
        this.removeNotification(notification.id);
      }, notification.duration);
    }
  }

  removeNotification(id: string): void {
    const current = this.notificationsSubject.value;
    const filtered = current.filter(n => n.id !== id);
    this.notificationsSubject.next(filtered);
  }

  clearAll(): void {
    this.notificationsSubject.next([]);
  }

  private generateId(): string {
    return Math.random().toString(36).substr(2, 9);
  }
}
