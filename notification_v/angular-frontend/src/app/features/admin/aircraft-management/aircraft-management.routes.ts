import { Routes } from '@angular/router';

export const aircraftManagementRoutes: Routes = [
  {
    path: '',
    loadComponent: () => import('./aircraft-management.component').then(c => c.AircraftManagementComponent)
  }
];

export default aircraftManagementRoutes;
