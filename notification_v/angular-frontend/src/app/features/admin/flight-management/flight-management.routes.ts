import { Routes } from '@angular/router';

export const flightManagementRoutes: Routes = [
  {
    path: '',
    loadComponent: () => import('./flight-management.component').then(c => c.FlightManagementComponent)
  },
  {
    path: 'edit/:id',
    loadComponent: () => import('../edit-flight/edit-flight.component').then(c => c.EditFlightComponent)
  }
];

export default flightManagementRoutes;
