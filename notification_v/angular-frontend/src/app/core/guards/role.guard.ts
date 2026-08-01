import { Injectable } from '@angular/core';
import { CanActivate, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, map } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { UserRole } from '../models/user.model';

@Injectable({
  providedIn: 'root'
})
export class RoleGuard implements CanActivate {
  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  canActivate(route: ActivatedRouteSnapshot): Observable<boolean> {
    const expectedRoles = route.data['roles'] as UserRole[];
    // Attempt eager restoration so user/role is available immediately after reload
    this.authService.resumeSessionIfPossible();
    return this.authService.currentUser$.pipe(
      map(user => {
        if (!user) {
          this.router.navigate(['/auth/login']);
          return false;
        }
        if (expectedRoles && !expectedRoles.includes(user.role)) {
          if (user.role === UserRole.ADMIN) {
            this.router.navigate(['/admin/dashboard']);
          } else if (user.role === UserRole.PASSENGER) {
            this.router.navigate(['/passenger/dashboard']);
          } else {
            this.router.navigate(['/']);
          }
          return false;
        }
        return true;
      })
    );
  }
}
