export const environment = {
  production: true,
  apiUrl: 'https://api.airtravel.com/api',
  apiGateway: 'https://api.airtravel.com/api', // Added missing apiGateway property
  authService: 'https://api.airtravel.com/api/auth',
  flightService: 'https://api.airtravel.com/api/flights',
  aircraftService: 'https://api.airtravel.com/api/aircraft',
  crewService: 'https://api.airtravel.com/api/crew',
  routeService: 'https://api.airtravel.com/api/routes',
  bookingService: 'https://api.airtravel.com/api/bookings',
  passengerBookingService: 'https://api.airtravel.com/api/passenger/bookings',
  passengerFlightService: 'https://api.airtravel.com/api/passenger/flights',
  notificationService: 'https://api.airtravel.com/api/notifications',
  websocketUrl: 'wss://api.airtravel.com/ws',
  jwtTokenKey: 'air-travel-jwt-token',
  refreshTokenKey: 'air-travel-refresh-token',
  tokenExpiryBuffer: 300000, // 5 minutes in milliseconds
  useDirectNotificationEndpoint: true // Added flag for production
};
