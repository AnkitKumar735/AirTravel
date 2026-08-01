export interface PassengerNotification {
  id: number;
  type: string; // BOOKING_CONFIRMED, BOOKING_CANCELLED, FLIGHT_DELAYED, FLIGHT_CANCELLED
  title: string;
  message: string;
  flightId?: number;
  bookingId?: number;
  createdAt: string; // ISO timestamp
  // Computed client-side
  relativeTime?: string;
}

