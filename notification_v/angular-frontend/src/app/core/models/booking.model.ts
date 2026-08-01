import { TravelClass } from './flight.model';

// Re-export TravelClass for convenience
export { TravelClass } from './flight.model';

// Booking Models
export interface Booking {
  bookingId: number;
  bookingReference: string;
  userId: number;
  flightId: number;
  passengerName: string;
  passengerEmail: string;
  passengerPhone?: string;
  seatsBooked: number;
  passengerCount?: number; // Added for passenger dashboard compatibility
  travelClass: TravelClass;
  unitPrice: number;
  totalAmount: number;
  // Added pricing breakdown
  convenienceFee?: number;
  gstAmount?: number;
  bookingStatus: BookingStatus;
  paymentStatus: PaymentStatus;
  bookingDate: string;
  cancelledAt?: string;
  paymentMethod?: PaymentMethod;
  paymentReference?: string;
  paymentCompletedAt?: string;
  flightDetails?: {
    flightNumber: string;
    route: string;
    departureTime: string;
    arrivalTime: string;
    originalDepartureTime?: string | null;
    delayMinutes?: number | null;
  };
  canCancel?: boolean;
  passengers?: PassengerInfo[]; // Added for multi-passenger bookings
}

export interface PassengerInfo {
  name: string;
  email: string;
  phone?: string;
  seatIndex?: number;
}

export enum BookingStatus {
  CONFIRMED = 'CONFIRMED',
  CANCELLED = 'CANCELLED',
  PENDING_PAYMENT = 'PENDING_PAYMENT'
}

export enum PaymentStatus {
  PENDING = 'PENDING',
  COMPLETED = 'COMPLETED',
  FAILED = 'FAILED',
  REFUNDED = 'REFUNDED',
  REFUND_PENDING = 'REFUND_PENDING'
}

export enum PaymentMethod {
  CREDIT_CARD = 'CREDIT_CARD',
  DEBIT_CARD = 'DEBIT_CARD',
  UPI = 'UPI',
  NET_BANKING = 'NET_BANKING',
  DIGITAL_WALLET = 'DIGITAL_WALLET'
}

// Booking Request Models
export interface BookingRequest {
  flightId: number;
  passengerName: string;
  passengerEmail: string;
  passengerPhone?: string;
  seatsBooked: number;
  travelClass: TravelClass;
  passengers?: PassengerInfo[]; // new optional list when seatsBooked > 1
}

export interface PaymentRequest {
  paymentMethod: PaymentMethod;
  cardNumber?: string;
  expiryDate?: string;
  cvv?: string;
  cardHolderName?: string;
  upiId?: string;
  paymentReference?: string;
}

// Booking Statistics - Enhanced for passenger dashboard
export interface BookingStatistics {
  totalBookings: number;
  confirmedBookings: number;
  cancelledBookings: number;
  pendingBookings: number;
  upcomingFlights: number; // Added for passenger dashboard
  totalAmountSpent: number;
  memberSince: string;
  frequentDestination?: string; // Added for passenger dashboard
  totalMilesTraveled?: number; // Added for passenger dashboard
}
