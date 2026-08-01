import { Injectable } from '@angular/core';
import { CanActivate, Router, ActivatedRouteSnapshot, RouterStateSnapshot } from '@angular/router';
import { Observable, map } from 'rxjs';
import { AuthService } from '../services/auth.service';

@Injectable({
  providedIn: 'root'
})
export class AuthGuard implements CanActivate {
  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot): Observable<boolean> {
    // Attempt eager session resume (idempotent) so BehaviorSubjects reflect stored token on hard reload
    this.authService.resumeSessionIfPossible();
    return this.authService.isAuthenticated$.pipe(
      map(isAuthenticated => {
        if (!isAuthenticated) {
          const returnUrl = state.url;
          localStorage.setItem('returnUrl', returnUrl);
          if (state.url.includes('book-flight')) {
            const queryParams = route.queryParams;
            if (queryParams['flightId']) {
              localStorage.setItem('pendingBooking', JSON.stringify({
                flightId: queryParams['flightId'],
                passengers: queryParams['passengers'],
                travelClass: queryParams['travelClass']
              }));
            }
          }
          this.router.navigate(['/auth/login'], { queryParams: { returnUrl } });
          return false;
        }
        return true;
      })
    );
  }
}
