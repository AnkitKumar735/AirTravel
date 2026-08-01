import { Routes } from '@angular/router';
import { AdminDashboardComponent } from './admin-dashboard/admin-dashboard.component';
import { CreateFlightComponent } from './create-flight/create-flight.component';
import { EditFlightComponent } from './edit-flight/edit-flight.component';
import { CreateAircraftComponent } from './create-aircraft/create-aircraft.component';
import { CreateCrewComponent } from './create-crew/create-crew.component';
import { CreateRouteComponent } from './create-route/create-route.component';
import { AircraftManagementComponent } from './aircraft-management/aircraft-management.component';
import { FlightManagementComponent } from './flight-management/flight-management.component';
import { CrewManagementComponent } from './crew-management/crew-management.component';
import { RouteManagementComponent } from './route-management/route-management.component';
import { FlightBookingsComponent } from './flight-bookings/flight-bookings.component';

export const adminRoutes: Routes = [
  {
    path: '',
    redirectTo: 'dashboard',
    pathMatch: 'full'
  },
  {
    path: 'dashboard',
    component: AdminDashboardComponent
  },
  {
    path: 'flights/create',
    component: CreateFlightComponent
  },
  {
    path: 'flights/edit/:id',
    component: EditFlightComponent
  },
  {
    path: 'flights/manage',
    component: FlightManagementComponent
  },
  {
    path: 'aircraft/create',
    component: CreateAircraftComponent
  },
  {
    path: 'aircraft/manage',
    component: AircraftManagementComponent
  },
  {
    path: 'crew/create',
    component: CreateCrewComponent
  },
  {
    path: 'crew/manage',
    component: CrewManagementComponent
  },
  {
    path: 'routes/create',
    component: CreateRouteComponent
  },
  {
    path: 'routes/manage',
    component: RouteManagementComponent
  },
  {
    path: 'flights/:flightId/bookings',
    component: FlightBookingsComponent
  },
  {
    path: 'flights',
    redirectTo: 'flights/manage',
    pathMatch: 'full'
  },
  {
    path: 'aircraft',
    redirectTo: 'aircraft/manage',
    pathMatch: 'full'
  },
  {
    path: 'crew',
    redirectTo: 'crew/manage',
    pathMatch: 'full'
  },
  {
    path: 'routes',
    redirectTo: 'routes/manage',
    pathMatch: 'full'
  }
];
