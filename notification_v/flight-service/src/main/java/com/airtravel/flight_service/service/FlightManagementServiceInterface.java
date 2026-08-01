package com.airtravel.flight_service.service;

import com.airtravel.flight_service.dto.FlightRequest;
import com.airtravel.flight_service.dto.FlightResponse;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Flight Management Service Interface for Epic 2 - Complete Flight Operations
 * Defines contract for flight management operations
 */
public interface FlightManagementServiceInterface {

    /**
     * Story 2.1.1: Create new flight
     */
    FlightResponse createFlight(FlightRequest request, Long adminId);

    /**
     * Story 2.1.1: Update existing flight
     */
    FlightResponse updateFlight(Long flightId, FlightRequest request);

    /**
     * Story 2.1.1: Delete flight (Admin only)
     */
    void deleteFlight(Long flightId);

    /**
     * Alternative: Cancel flight instead of deleting (when bookings exist)
     */
    FlightResponse cancelFlightWithBookings(Long flightId, String reason);

    /**
     * Get all flights
     */
    List<FlightResponse> getAllFlights();

    /**
     * Get flight by ID
     */
    FlightResponse getFlightById(Long flightId);

    /**
     * Story 2.2.1: Assign aircraft to flight
     */
    FlightResponse assignAircraftToFlight(Long flightId, Long aircraftId);

    /**
     * Story 2.2.1: Assign crew to flight
     */
    FlightResponse assignCrewToFlight(Long flightId, Long crewId);

    /**
     * Story 2.2.1: Assign route to flight
     */
    FlightResponse assignRouteToFlight(Long flightId, Long routeId);

    /**
     * Story 2.3.1: Update flight status
     */
    FlightResponse updateFlightStatus(Long flightId, String status);

    /**
     * Search flights for passengers
     */
    List<FlightResponse> searchFlights(String originCity, String destinationCity, LocalDateTime departureDate);

    /**
     * Get available destinations
     */
    List<String> getAvailableDestinations();

    /**
     * Get available origins
     */
    List<String> getAvailableOrigins();
}
