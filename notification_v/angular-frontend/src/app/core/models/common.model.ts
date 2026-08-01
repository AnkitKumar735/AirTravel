// Aircraft Models
export interface Aircraft {
  aircraftId: number;
  aircraftNumber?: string; // added optional internal unique number
  aircraftCode: string;
  model: string;
  manufacturer: string;
  capacity: number;
  status: AircraftStatus;
  createdAt: string;
  updatedAt?: string;
  // Seat configuration properties
  economySeats?: number;
  businessSeats?: number;
  firstClassSeats?: number;
  seatConfigurationLocked?: boolean;
}

export enum AircraftStatus {
  ACTIVE = 'ACTIVE',
  MAINTENANCE = 'MAINTENANCE',
  INACTIVE = 'INACTIVE'  // Changed from RETIRED to INACTIVE
}

// Route Models
export interface Route {
  routeId: number;
  routeCode: string;
  originCity: string;
  destinationCity: string;
  originAirport: string;
  destinationAirport: string;
  distanceKm: number;
  estimatedDurationMinutes: number;
  createdAt: string;
  updatedAt?: string;
  // Legacy optional fields for older UI references (if any)
  distance?: number;
  estimatedDuration?: number;
}

// Crew Models
export interface Crew {
  crewId: number;
  crewCode: string;
  name: string; // Changed from firstName/lastName to single name field
  position: CrewPosition;
  status: CrewStatus;
  createdAt: string;
}

export enum CrewPosition {
  PILOT = 'PILOT',
  CO_PILOT = 'CO_PILOT', // Changed from CAPTAIN
  FLIGHT_ATTENDANT = 'FLIGHT_ATTENDANT'
  // Removed CHIEF_STEWARD as it's not in backend
}

export enum CrewStatus {
  AVAILABLE = 'AVAILABLE', // Changed to match backend
  ASSIGNED = 'ASSIGNED',   // Changed to match backend
  UNAVAILABLE = 'UNAVAILABLE' // Changed to match backend
}

export enum CrewRole {
  PILOT = 'PILOT',
  CO_PILOT = 'CO_PILOT',
  FLIGHT_ATTENDANT = 'FLIGHT_ATTENDANT',
  CABIN_MANAGER = 'CABIN_MANAGER'
}

// Notification Models
export interface Notification {
  id: number;
  userId: number;
  title: string;
  message: string;
  type: NotificationType;
  read: boolean;
  createdAt: string;
  data?: any;
}

export enum NotificationType {
  INFO = 'INFO',
  WARNING = 'WARNING',
  ERROR = 'ERROR',
  SUCCESS = 'SUCCESS',
  FLIGHT_UPDATE = 'FLIGHT_UPDATE',
  BOOKING_CONFIRMATION = 'BOOKING_CONFIRMATION',
  BOOKING_CANCELLATION = 'BOOKING_CANCELLATION'
}
