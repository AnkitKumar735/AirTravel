import { Routes } from '@angular/router';

export const crewManagementRoutes: Routes = [
  {
    path: '',
    loadComponent: () => import('./crew-management.component').then(c => c.CrewManagementComponent)
  }
];

export default crewManagementRoutes;
