import { Routes } from '@angular/router';

export const userManagementRoutes: Routes = [
  {
    path: '',
    loadComponent: () => import('./user-management.component').then(c => c.UserManagementComponent)
  }
];

export default userManagementRoutes;
