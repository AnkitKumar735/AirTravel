import { Routes } from '@angular/router';

export const routeManagementRoutes: Routes = [
  {
    path: '',
    loadComponent: () => import('./route-management.component').then(c => c.RouteManagementComponent)
  }
];

export default routeManagementRoutes;
