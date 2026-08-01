import { Routes } from '@angular/router';
import { PassengerDashboardComponent } from './passenger-dashboard/passenger-dashboard.component';
import { FlightSearchComponent } from './flight-search/flight-search.component';
import { FlightBookingComponent } from './flight-booking/flight-booking.component';
import { BookingHistoryComponent } from './booking-history/booking-history.component';
import { PaymentComponent } from './payment/payment.component';
import { BookingConfirmationComponent } from './booking-confirmation/booking-confirmation.component';

export const passengerRoutes: Routes = [
  {
    path: '',
    redirectTo: 'dashboard',
    pathMatch: 'full'
  },
  {
    path: 'dashboard',
    component: PassengerDashboardComponent
  },
  {
    path: 'search',
    component: FlightSearchComponent
  },
  {
    path: 'flight-booking',
    component: FlightBookingComponent
  },
  {
    path: 'payment',
    component: PaymentComponent
  },
  {
    path: 'booking-confirmation',
    component: BookingConfirmationComponent
  },
  {
    path: 'booking-history',
    component: BookingHistoryComponent
  },
  // New route: direct booking detail (used by notification click)
  {
    path: 'bookings/:id',
    component: BookingHistoryComponent
  },
  // Legacy route aliases
  {
    path: 'book-flight',
    redirectTo: 'flight-booking'
  },
  {
    path: 'bookings',
    redirectTo: 'booking-history'
  }
];
