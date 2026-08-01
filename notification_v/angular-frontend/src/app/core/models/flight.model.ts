import { Crew, CrewRole } from './common.model';

// Flight Models
export interface Flight {
  flightId: number;
  flightNumber: string;
  originCity: string;
  destinationCity: string;
  departureTime: string;
  arrivalTime: string;
  economyPrice: number;
  businessPrice: number;
  firstClassPrice: number;
  // Added optional basePrice to align with frontend usage in edit/create components and search service
  basePrice?: number;
  economySeats: number;
  businessSeats: number;
  firstClassSeats: number;
  availableEconomySeats: number;
  availableBusinessSeats: number;
  availableFirstClassSeats: number;
  totalSeats: number;
  availableSeats: number;
  status: FlightStatus;
  // Delay tracking (optional)
  originalDepartureTime?: string | null;
  delayMinutes?: number | null;
  aircraftId?: number; // Added missing field
  routeId?: number; // Added missing field
  aircraft?: Aircraft;
  route?: Route;
  assignedCrew?: Crew[];
  createdAt: string;
  updatedAt?: string;
}

export enum FlightStatus {
  SCHEDULED = 'SCHEDULED',
  DELAYED = 'DELAYED',
  DEPARTED = 'DEPARTED',
  ARRIVED = 'ARRIVED',
  CANCELLED = 'CANCELLED'
}

export enum TravelClass {
  ECONOMY = 'ECONOMY',
  BUSINESS = 'BUSINESS',
  FIRST_CLASS = 'FIRST_CLASS'
}

// Aircraft Model
export interface Aircraft {
  aircraftId: number;
  model: string;
  manufacturer: string;
  totalSeats: number;
  economySeats: number;
  businessSeats: number;
  firstClassSeats: number;
  status: 'ACTIVE' | 'MAINTENANCE' | 'RETIRED';
  registrationNumber: string;
  yearManufactured?: number;
  lastMaintenanceDate?: string;
  nextMaintenanceDate?: string;
}

// Route Model
export interface Route {
  routeId: number;
  origin: string;
  destination: string;
  distance: number;
  estimatedDuration: string;
  status: 'ACTIVE' | 'INACTIVE';
  createdAt: string;
  updatedAt?: string;
}

// Flight Search Models
export interface FlightSearchRequest {
  origin: string;
  destination: string;
  departureDate: string;
  returnDate?: string;
  passengers: number;
  travelClass: TravelClass;
  page?: number;
  size?: number;
}

export interface FlightSearchResult {
  flightId: number;
  flightNumber: string;
  origin: string;
  destination: string;
  departureTime: string;
  arrivalTime: string;
  duration: string;
  selectedClass: string;
  selectedClassLabel?: string; // Added human-readable label for selected class
  pricePerSeat: number;
  totalPrice: number;
  availableSeats: number;
  canBook: boolean;
  status: FlightStatus; // Add missing status property
  // Delay tracking
  originalDepartureTime?: string | null;
  delayMinutes?: number | null;
  aircraft?: {
    model: string;
    manufacturer: string;
  };
  classOptions: {
    economy: ClassOption;
    business: ClassOption;
    firstClass: ClassOption;
  };
}

export interface ClassOption {
  available: number;
  total: number;
  price: number;
}

// Flight Form Models
export interface FlightRequest {
  flightNumber: string;
  aircraftId?: number;
  routeId?: number;
  departureTime: string;
  arrivalTime: string;
  economyPrice: number;
  businessPrice: number;
  firstClassPrice: number;
}
