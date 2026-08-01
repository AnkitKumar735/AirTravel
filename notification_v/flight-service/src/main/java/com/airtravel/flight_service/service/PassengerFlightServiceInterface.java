package com.airtravel.flight_service.service;

import com.airtravel.flight_service.entity.Flight;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

/**
 * Passenger Flight Service Interface
 * Defines business logic operations for passenger flight search and booking
 */
public interface PassengerFlightServiceInterface {

    /**
     * Search available flights with pagination
     */
    Map<String, Object> searchFlights(String origin, String destination, LocalDate departureDate,
                                      LocalDate returnDate, int passengers, String travelClass,
                                      int page, int size, String sortBy);

    /**
     * Get flight details for booking
     */
    Map<String, Object> getFlightDetails(Long flightId);

    /**
     * Get popular destinations
     */
    Map<String, Object> getPopularDestinations();

    /**
     * Get flight classes and pricing
     */
    Map<String, Object> getFlightClasses(Long flightId);

    /**
     * Get flight by ID
     */
    Optional<Flight> getFlightById(Long flightId);

    /**
     * Search available flights (paginated)
     */
    Page<Flight> findAvailableFlights(String origin, String destination,
                                      LocalDateTime startTime, LocalDateTime endTime,
                                      Flight.FlightStatus status, Pageable pageable);

    /**
     * Check if flight has available seats for travel class
     */
    boolean hasAvailableSeats(Flight flight, String travelClass, int passengers);

    /**
     * Get available seats count for specific travel class
     */
    int getAvailableSeatsForClass(Flight flight, Flight.TravelClass travelClass);

    /**
     * Calculate flight duration
     */
    String calculateDuration(LocalDateTime departure, LocalDateTime arrival);
}
