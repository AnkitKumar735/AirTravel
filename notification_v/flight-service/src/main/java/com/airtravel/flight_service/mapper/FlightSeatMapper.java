package com.airtravel.flight_service.mapper;

import com.airtravel.flight_service.dto.FlightSeatResponse;
import com.airtravel.flight_service.entity.Flight;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Mapper for Flight Seat operations DTOs
 */
@Component
public class FlightSeatMapper {

    /**
     * Create FlightSeatResponse from Flight entity and booking details
     */
    public FlightSeatResponse toSeatResponse(Flight flight, String travelClass,
                                           Integer seatsBooked, boolean bookingSuccessful,
                                           String message) {
        if (flight == null) {
            return null;
        }

        FlightSeatResponse response = new FlightSeatResponse();
        response.setFlightId(flight.getFlightId());
        response.setFlightNumber(flight.getFlightNumber());
        response.setTravelClass(travelClass);
        response.setSeatsBooked(seatsBooked);
        response.setBookingSuccessful(bookingSuccessful);
        response.setMessage(message);

        // Set seat availability based on travel class
        switch (travelClass.toUpperCase()) {
            case "ECONOMY":
                response.setAvailableSeats(flight.getAvailableEconomySeats());
                response.setTotalSeats(flight.getEconomySeats());
                break;
            case "BUSINESS":
                response.setAvailableSeats(flight.getAvailableBusinessSeats());
                response.setTotalSeats(flight.getBusinessSeats());
                break;
            case "FIRST_CLASS":
                response.setAvailableSeats(flight.getAvailableFirstClassSeats());
                response.setTotalSeats(flight.getFirstClassSeats());
                break;
        }

        // Create seat availability breakdown
        Map<String, Integer> seatAvailability = new HashMap<>();
        seatAvailability.put("ECONOMY", flight.getAvailableEconomySeats());
        seatAvailability.put("BUSINESS", flight.getAvailableBusinessSeats());
        seatAvailability.put("FIRST_CLASS", flight.getAvailableFirstClassSeats());
        response.setSeatAvailability(seatAvailability);

        return response;
    }

    /**
     * Create error response for seat booking operations
     */
    public FlightSeatResponse createErrorResponse(Long flightId, String flightNumber,
                                                String travelClass, String message) {
        FlightSeatResponse response = new FlightSeatResponse();
        response.setFlightId(flightId);
        response.setFlightNumber(flightNumber);
        response.setTravelClass(travelClass);
        response.setSeatsBooked(0);
        response.setBookingSuccessful(false);
        response.setMessage(message);
        return response;
    }
}
