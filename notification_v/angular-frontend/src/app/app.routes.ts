import { Routes } from '@angular/router';
import { AuthGuard } from './core/guards/auth.guard';
import { RoleGuard } from './core/guards/role.guard';
import { UserRole } from './core/models/user.model';
import { LandingPageComponent } from './features/landing-page/landing-page.component';

export const routes: Routes = [
  // Landing page root
  { path: '', component: LandingPageComponent },

  // Authentication routes
  {
    path: 'auth',
    loadChildren: () => import('./features/auth/auth.routes').then(m => m.authRoutes)
  },

  // Admin routes
  {
    path: 'admin',
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: [UserRole.ADMIN] },
    loadChildren: () => import('./features/admin/admin.routes').then(m => m.adminRoutes)
  },

  // Passenger routes
  {
    path: 'passenger',
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: [UserRole.PASSENGER] },
    loadChildren: () => import('./features/passenger/passenger.routes').then(m => m.passengerRoutes)
  },

  // Wildcard route
  {
    path: '**',
    redirectTo: ''
  }
];
