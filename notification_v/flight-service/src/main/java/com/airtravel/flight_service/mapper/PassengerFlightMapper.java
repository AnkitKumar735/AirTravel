package com.airtravel.flight_service.mapper;

import com.airtravel.flight_service.dto.PassengerFlightResponse;
import com.airtravel.flight_service.entity.Flight;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Mapper for Passenger Flight Search operations
 */
@Component
public class PassengerFlightMapper {

    /**
     * Convert Flight entity to PassengerFlightResponse DTO
     */
    public PassengerFlightResponse toPassengerResponse(Flight flight) {
        if (flight == null) {
            return null;
        }

        PassengerFlightResponse response = new PassengerFlightResponse();
        response.setFlightId(flight.getFlightId());
        response.setFlightNumber(flight.getFlightNumber());
        response.setOriginCity(flight.getOriginCity());
        response.setDestinationCity(flight.getDestinationCity());
        response.setDepartureTime(flight.getDepartureTime());
        response.setArrivalTime(flight.getArrivalTime());
        response.setStatus(flight.getStatus() != null ? flight.getStatus().name() : null);

        // Set origin and destination airports from route if available
        if (flight.getRoute() != null) {
            response.setOriginAirport(flight.getRoute().getOriginAirport());
            response.setDestinationAirport(flight.getRoute().getDestinationAirport());
        }

        // Set aircraft information if available
        if (flight.getAircraft() != null) {
            response.setAircraftModel(flight.getAircraft().getModel());
            response.setAircraftCode(flight.getAircraft().getAircraftCode());
        }

        // Set pricing information
        response.setEconomyPrice(flight.getEconomyPrice());
        response.setBusinessPrice(flight.getBusinessPrice());
        response.setFirstClassPrice(flight.getFirstClassPrice());

        // Set seat availability
        response.setEconomySeatsAvailable(flight.getAvailableEconomySeats());
        response.setBusinessSeatsAvailable(flight.getAvailableBusinessSeats());
        response.setFirstClassSeatsAvailable(flight.getAvailableFirstClassSeats());

        // Calculate and set duration
        if (flight.getDepartureTime() != null && flight.getArrivalTime() != null) {
            Duration duration = Duration.between(flight.getDepartureTime(), flight.getArrivalTime());
            long hours = duration.toHours();
            long minutes = duration.toMinutesPart();
            response.setDuration(String.format("%dh %dm", hours, minutes));
        }

        // Set class details
        Map<String, Object> classDetails = new HashMap<>();

        Map<String, Object> economyDetails = new HashMap<>();
        economyDetails.put("price", flight.getEconomyPrice());
        economyDetails.put("available", flight.getAvailableEconomySeats());
        economyDetails.put("total", flight.getEconomySeats());
        classDetails.put("ECONOMY", economyDetails);

        Map<String, Object> businessDetails = new HashMap<>();
        businessDetails.put("price", flight.getBusinessPrice());
        businessDetails.put("available", flight.getAvailableBusinessSeats());
        businessDetails.put("total", flight.getBusinessSeats());
        classDetails.put("BUSINESS", businessDetails);

        Map<String, Object> firstClassDetails = new HashMap<>();
        firstClassDetails.put("price", flight.getFirstClassPrice());
        firstClassDetails.put("available", flight.getAvailableFirstClassSeats());
        firstClassDetails.put("total", flight.getFirstClassSeats());
        classDetails.put("FIRST_CLASS", firstClassDetails);

        response.setClassDetails(classDetails);

        return response;
    }

    /**
     * Convert list of Flight entities to list of PassengerFlightResponse DTOs
     */
    public List<PassengerFlightResponse> toPassengerResponseList(List<Flight> flights) {
        if (flights == null) {
            return null;
        }
        return flights.stream()
                .map(this::toPassengerResponse)
                .collect(Collectors.toList());
    }

    /**
     * Add pagination information to response
     */
    public void addPaginationInfo(PassengerFlightResponse response, int totalResults,
                                  int currentPage, int totalPages) {
        if (response != null) {
            response.setTotalResults(totalResults);
            response.setCurrentPage(currentPage);
            response.setTotalPages(totalPages);
        }
    }
}
