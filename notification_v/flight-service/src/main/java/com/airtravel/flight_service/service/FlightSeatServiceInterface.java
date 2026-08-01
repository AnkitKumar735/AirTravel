package com.airtravel.flight_service.service;

import com.airtravel.flight_service.entity.Flight;

import java.util.Map;
import java.util.Optional;

/**
 * Flight Seat Service Interface
 * Defines business logic operations for flight seat management
 */
public interface FlightSeatServiceInterface {

    /**
     * Book seats for a specific travel class
     */
    Map<String, Object> bookSeats(Long flightId, String travelClass, Integer seatsToBook);

    /**
     * Release seats for a specific travel class (for cancellations)
     */
    Map<String, Object> releaseSeats(Long flightId, String travelClass, Integer seatsToRelease);

    /**
     * Get detailed flight information for booking service
     */
    Map<String, Object> getFlightDetailsForBooking(Long flightId);

    /**
     * Get flight by ID
     */
    Optional<Flight> getFlightById(Long flightId);

    /**
     * Check seat availability for a flight and travel class
     */
    boolean checkSeatAvailability(Long flightId, String travelClass, Integer seatsNeeded);

    /**
     * Get available seats count for a specific travel class
     */
    int getAvailableSeatsForClass(Long flightId, String travelClass);
}
