export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api',
  apiGateway: 'http://localhost:8080/api',
  authService: 'http://localhost:8080/api/auth',
  flightService: 'http://localhost:8080/api/flights',
  aircraftService: 'http://localhost:8080/api/aircraft',
  crewService: 'http://localhost:8080/api/crew',
  routeService: 'http://localhost:8080/api/routes',
  bookingService: 'http://localhost:8080/api/bookings',
  passengerBookingService: 'http://localhost:8080/api/passenger/bookings',
  passengerFlightService: 'http://localhost:8080/api/passenger/flights',
  notificationService: 'http://localhost:8080/api/notifications',
  websocketUrl: 'ws://localhost:8080/ws',
  jwtTokenKey: 'air-travel-jwt-token',
  refreshTokenKey: 'air-travel-refresh-token',
  tokenExpiryBuffer: 300000 // 5 minutes in milliseconds
  ,useDirectNotificationEndpoint: false
};
