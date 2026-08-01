import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map, switchMap, of, catchError, defer, Subject } from 'rxjs'; // Added Subject
import { environment } from '../../../environments/environment';
import { PassengerNotification } from '../models/notification.model';

interface HistoryApiResponse {
  recentNotifications?: any[];
  statistics?: any;
  data?: any; // potential wrapper
  content?: any;
  [key: string]: any;
}

@Injectable({ providedIn: 'root' })
export class PassengerNotificationService {
  constructor(private http: HttpClient) {}

  // Added manual refresh trigger
  private refreshSubject = new Subject<void>();
  refresh$ = this.refreshSubject.asObservable();
  triggerRefresh(): void { this.refreshSubject.next(); }

  private pushSubject = new Subject<PassengerNotification>();
  push$ = this.pushSubject.asObservable();
  // Added: flag to permanently disable direct endpoint after hard failure
  private directDisabled = false;

  pushNotification(partial: Partial<PassengerNotification>) {
    const nowIso = new Date().toISOString();
    const generatedId = Date.now() + Math.floor(Math.random()*1000);
    const notif: PassengerNotification = {
      id: (typeof partial.id === 'number' && Number.isFinite(partial.id)) ? partial.id : generatedId,
      type: partial.type || 'INFO',
      title: partial.title || this.deriveTitle(partial.type || 'INFO'),
      message: partial.message || '',
      createdAt: partial.createdAt || nowIso
    };
    if (partial.flightId !== undefined && partial.flightId !== null && Number.isFinite(Number(partial.flightId))) {
      notif.flightId = Number(partial.flightId);
    }
    if (partial.bookingId !== undefined && partial.bookingId !== null && Number.isFinite(Number(partial.bookingId))) {
      notif.bookingId = Number(partial.bookingId);
    }
    this.pushSubject.next(notif);
  }

  private logKeys(label: string, obj: any) {
    try { console.debug(`[PassengerNotificationService] ${label} keys:`, obj ? Object.keys(obj) : 'null'); } catch {}
  }

  /**
   * Attempt to fetch recent notifications with multiple resilient strategies:
   * 1. Call passenger booking history endpoint (enriched backend)
   * 2. If missing, call passenger statistics endpoint
   * 3. If still missing, call generic booking history endpoint (in case gateway rewrites path)
   * 4. Deep-search entire JSON objects for any array that matches notification shape
   */
  getRecentNotifications(limit: number = 20): Observable<PassengerNotification[]> {
    const ts = Date.now();
    const directUrl = `${environment.notificationService}/recent?limit=${limit}&_ts=${ts}`;
    const passengerHistoryUrl = `${environment.passengerBookingService}/history?page=0&size=1&sortBy=bookingDate&sortDir=desc&_ts=${ts}`;
    const passengerStatsUrl = `${environment.passengerBookingService}/statistics?_ts=${ts}`;
    const genericHistoryUrl = `${environment.bookingService}/history?page=0&size=1&sortBy=bookingDate&sortDir=desc&_ts=${ts}`;

    const fallbackChain$ = defer(() => this.http.get<HistoryApiResponse>(passengerHistoryUrl)).pipe(
      switchMap(resp => {
        this.logKeys('passengerHistory response', resp);
        const list1 = this.extractNotifications(resp);
        if (list1.length) return of(this.mapList(list1, limit));
        return this.http.get<HistoryApiResponse>(passengerStatsUrl).pipe(
          switchMap(stats => {
            this.logKeys('passengerStatistics response', stats);
            const list2 = this.extractNotifications(stats);
            if (list2.length) return of(this.mapList(list2, limit));
            return this.http.get<HistoryApiResponse>(genericHistoryUrl).pipe(
              map(gen => {
                this.logKeys('genericHistory response', gen);
                const list3 = this.extractNotifications(gen);
                if (list3.length) return this.mapList(list3, limit);
                return [] as PassengerNotification[];
              })
            );
          })
        );
      }),
      catchError(err => {
        console.error('[PassengerNotificationService] Fallback chain failed', err);
        return of([]);
      })
    );

    // Respect feature flag + runtime disable
    const allowDirect = (environment as any).useDirectNotificationEndpoint !== false && !this.directDisabled;
    if (!allowDirect) {
      // Direct endpoint intentionally skipped (flag false or disabled after failure)
      return fallbackChain$;
    }

    return defer(() => this.http.get<any>(directUrl)).pipe(
      switchMap(directResp => {
        this.logKeys('directNotification response', directResp);
        const directList = this.extractNotifications(directResp);
        if (directList.length) {
          console.debug('[PassengerNotificationService] Using direct endpoint count:', directList.length);
          return of(this.mapList(directList, limit));
        }
        return fallbackChain$;
      }),
      catchError(err => {
        const status = err?.status;
        if (status === 503 || status === 404) {
          if (!this.directDisabled) {
            console.warn('[PassengerNotificationService] Disabling direct /notifications endpoint after status', status);
            this.directDisabled = true;
          }
          return fallbackChain$;
        }
        console.warn('[PassengerNotificationService] Direct endpoint error, using fallback', err);
        return fallbackChain$;
      })
    );
  }

  // Attempt to locate notifications array from multiple candidate locations / deep search
  private extractNotifications(resp: HistoryApiResponse | null | undefined): any[] {
    if (!resp) return [];
    if (Array.isArray(resp.recentNotifications) && resp.recentNotifications.length) return resp.recentNotifications;
    if (resp.data && Array.isArray(resp.data.recentNotifications) && resp.data.recentNotifications.length) return resp.data.recentNotifications;
    if (resp.statistics && Array.isArray(resp.statistics.recentNotifications) && resp.statistics.recentNotifications.length) return resp.statistics.recentNotifications;

    // Deep search (limited depth) for an array of objects with fields (id + message-like + optional type)
    const visited = new Set<any>();
    const results: any[] = [];

    const isNotificationShape = (arr: any[]): boolean => {
      if (!arr.length) return false;
      const sample = arr[0];
      const hasId = ('id' in sample) || ('notificationId' in sample);
      const hasMessage = ('message' in sample) || ('msg' in sample) || ('description' in sample);
      // type is helpful but not mandatory
      return hasId && hasMessage;
    };

    const dfs = (obj: any, depth: number) => {
      if (!obj || typeof obj !== 'object' || depth > 4 || visited.has(obj)) return;
      visited.add(obj);
      if (Array.isArray(obj)) {
        if (isNotificationShape(obj)) {
          results.push(...obj);
          return; // do not inspect deeper within notification array
        }
        obj.forEach(child => dfs(child, depth + 1));
        return;
      }
      Object.values(obj).forEach(v => dfs(v, depth + 1));
    };

    dfs(resp, 0);
    if (results.length) {
      console.debug('[PassengerNotificationService] Deep-search extracted notifications (relaxed shape):', results.length);
      return results;
    }
    return [];
  }

  private mapList(raw: any[], limit: number): PassengerNotification[] {
    if (!raw || !raw.length) return [];
    try { console.debug('[PassengerNotificationService] First notification sample:', raw[0]); } catch {}
    return raw.slice(0, limit).map(n => {
      const idCandidate = n.id ?? n.notificationId ?? n.notificationID ?? n.notification_id;
      let idNum = Number(idCandidate);
      if (!Number.isFinite(idNum)) idNum = Date.now() + Math.floor(Math.random()*1000);
      const notif: PassengerNotification = {
        id: idNum,
        type: n.type || n.eventType || 'INFO',
        title: n.title || this.deriveTitle(n.type || n.eventType),
        message: n.message || n.msg || n.description || '',
        createdAt: n.createdAt || n.occurredAt || n.timestamp || new Date().toISOString()
      };
      const flightCandidate = n.flightId ?? n.flightID ?? n.flight_id;
      const bookingCandidate = n.bookingId ?? n.bookingID ?? n.booking_id;
      const flightNum = Number(flightCandidate);
      if (Number.isFinite(flightNum)) notif.flightId = flightNum;
      const bookingNum = Number(bookingCandidate);
      if (Number.isFinite(bookingNum)) notif.bookingId = bookingNum;
      return notif;
    });
  }

  private deriveTitle(type: string): string {
    switch (type) {
      case 'BOOKING_CONFIRMED': return 'Booking Confirmed';
      case 'BOOKING_CANCELLED': return 'Booking Cancelled';
      case 'FLIGHT_DELAYED': return 'Flight Delayed';
      case 'FLIGHT_CANCELLED': return 'Flight Cancelled';
      default: return 'Notification';
    }
  }
}
