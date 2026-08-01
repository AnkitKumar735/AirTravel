package com.airtravel.booking_service.service;

import com.airtravel.booking_service.dto.BookingRequest;
import com.airtravel.booking_service.mapper.BookingMapper;
import java.util.List;
import java.util.Map;

/**
 * Booking Service Interface for Passenger Operations
 * Defines contract for booking management operations
 */
public interface BookingServiceInterface {

    /**
     * Book a flight for passenger
     */
    BookingMapper.BookingResponse bookFlight(BookingRequest request, Long userId);

    /**
     * Cancel booking
     */
    BookingMapper.BookingResponse cancelBooking(String bookingReference, Long userId);

    /**
     * Get passenger booking history
     */
    List<BookingMapper.BookingHistoryResponse> getPassengerBookingHistory(Long userId);

    /**
     * Get booking by reference
     */
    BookingMapper.BookingResponse getBookingByReference(String bookingReference, Long userId);

    /**
     * Search flights via Flight Service
     */
    List<Map<String, Object>> searchFlights(String originCity, String destinationCity, String departureDate);

    /**
     * Get available destinations from Flight Service
     */
    List<String> getAvailableDestinations();

    /**
     * Get available origins from Flight Service
     */
    List<String> getAvailableOrigins();
}
