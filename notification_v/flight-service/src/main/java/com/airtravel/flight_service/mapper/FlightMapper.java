package com.airtravel.flight_service.mapper;

import com.airtravel.flight_service.dto.FlightRequest;
import com.airtravel.flight_service.dto.FlightResponse;
import com.airtravel.flight_service.entity.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper for Flight entity and DTOs
 */
@Component
public class FlightMapper {

    /**
     * Convert FlightRequest to Flight entity
     */
    public Flight toEntity(FlightRequest request) {
        if (request == null) {
            return null;
        }

        Flight flight = new Flight();
        flight.setFlightNumber(request.getFlightNumber());
        flight.setOriginCity(request.getOriginCity());
        flight.setDestinationCity(request.getDestinationCity());
        flight.setDepartureTime(request.getDepartureTime());
        flight.setArrivalTime(request.getArrivalTime());
        flight.setPrice(request.getPrice());
        flight.setEconomyPrice(request.getEconomyPrice());
        flight.setBusinessPrice(request.getBusinessPrice());
        flight.setFirstClassPrice(request.getFirstClassPrice());
        flight.setTotalSeats(request.getTotalSeats());
        flight.setAvailableSeats(request.getTotalSeats());
        flight.setEconomySeats(request.getEconomySeats());
        flight.setBusinessSeats(request.getBusinessSeats());
        flight.setFirstClassSeats(request.getFirstClassSeats());
        flight.setStatus(Flight.FlightStatus.valueOf(request.getStatus()));

        // Map class-specific pricing (required by Flight entity)
        flight.setEconomyPrice(request.getEconomyPrice());
        flight.setBusinessPrice(request.getBusinessPrice());
        flight.setFirstClassPrice(request.getFirstClassPrice());

        // Map class-specific seating
        flight.setEconomySeats(request.getEconomySeats());
        flight.setBusinessSeats(request.getBusinessSeats());
        flight.setFirstClassSeats(request.getFirstClassSeats());

        // Set initial available seats for each class (same as total seats initially)
        flight.setAvailableEconomySeats(request.getEconomySeats());
        flight.setAvailableBusinessSeats(request.getBusinessSeats());
        flight.setAvailableFirstClassSeats(request.getFirstClassSeats());

        return flight;
    }

    /**
     * Convert Flight entity to FlightResponse
     */
    public FlightResponse toResponse(Flight flight) {
        if (flight == null) {
            return null;
        }

        FlightResponse response = new FlightResponse();
        response.setFlightId(flight.getFlightId());
        response.setFlightNumber(flight.getFlightNumber());
        response.setOriginCity(flight.getOriginCity());
        response.setDestinationCity(flight.getDestinationCity());
        response.setDepartureTime(flight.getDepartureTime());
        response.setArrivalTime(flight.getArrivalTime());
        response.setPrice(flight.getPrice());
        response.setEconomyPrice(flight.getEconomyPrice());
        response.setBusinessPrice(flight.getBusinessPrice());
        response.setFirstClassPrice(flight.getFirstClassPrice());
        response.setTotalSeats(flight.getTotalSeats());
        response.setEconomySeats(flight.getEconomySeats());
        response.setBusinessSeats(flight.getBusinessSeats());
        response.setFirstClassSeats(flight.getFirstClassSeats());
        response.setAvailableSeats(flight.getAvailableSeats());
        response.setAvailableEconomySeats(flight.getAvailableEconomySeats());
        response.setAvailableBusinessSeats(flight.getAvailableBusinessSeats());
        response.setAvailableFirstClassSeats(flight.getAvailableFirstClassSeats());
        response.setClassAvailability(flight.getClassAvailability());
        response.setStatus(flight.getStatus().name());
        response.setCreatedAt(flight.getCreatedAt());
        response.setUpdatedAt(flight.getUpdatedAt());
        response.setOriginalDepartureTime(flight.getOriginalDepartureTime());
        response.setDelayMinutes(flight.getDelayMinutes());

        // Map aircraft information
        if (flight.getAircraft() != null) {
            response.setAircraftId(flight.getAircraft().getAircraftId());
            response.setAircraftCode(flight.getAircraft().getAircraftCode());
            response.setAircraftModel(flight.getAircraft().getModel());
        }

        // Map route information
        if (flight.getRoute() != null) {
            response.setRouteId(flight.getRoute().getRouteId());
            response.setRouteCode(flight.getRoute().getRouteCode());
            response.setOriginAirport(flight.getRoute().getOriginAirport());
            response.setDestinationAirport(flight.getRoute().getDestinationAirport());
        }

        // Map crew information
        List<FlightResponse.CrewInfo> crewList = flight.getAssignedCrew().stream()
                .map(this::mapCrewToCrewInfo)
                .collect(Collectors.toList());
        response.setAssignedCrew(crewList);

        return response;
    }

    /**
     * Update Flight entity from FlightRequest
     */
    public void updateEntityFromRequest(Flight flight, FlightRequest request) {
        if (flight == null || request == null) {
            return;
        }

        // Handle potential delay logic for departure time changes
        if (request.getDepartureTime() != null) {
            if (flight.getDepartureTime() != null) {
                if (request.getDepartureTime().isAfter(flight.getDepartureTime()) ||
                        (flight.getOriginalDepartureTime() != null && !request.getDepartureTime().isEqual(flight.getDepartureTime()))) {
                    // Use unified delay handler (also covers moving earlier & potential reset)
                    flight.applyDelayedDeparture(request.getDepartureTime());
                } else {
                    flight.setDepartureTime(request.getDepartureTime());
                }
            } else {
                flight.setDepartureTime(request.getDepartureTime());
            }
        }

        if (request.getArrivalTime() != null) {
            flight.setArrivalTime(request.getArrivalTime());
        }

        flight.setFlightNumber(request.getFlightNumber());
        flight.setOriginCity(request.getOriginCity());
        flight.setDestinationCity(request.getDestinationCity());
        flight.setPrice(request.getPrice());
        flight.setTotalSeats(request.getTotalSeats());

        // Update pricing fields
        if (request.getEconomyPrice() != null) flight.setEconomyPrice(request.getEconomyPrice());
        if (request.getBusinessPrice() != null) flight.setBusinessPrice(request.getBusinessPrice());
        if (request.getFirstClassPrice() != null) flight.setFirstClassPrice(request.getFirstClassPrice());

        // Update seat counts
        if (request.getEconomySeats() != null) flight.setEconomySeats(request.getEconomySeats());
        if (request.getBusinessSeats() != null) flight.setBusinessSeats(request.getBusinessSeats());
        if (request.getFirstClassSeats() != null) flight.setFirstClassSeats(request.getFirstClassSeats());
    }

    /**
     * Convert list of Flight entities to list of FlightResponse DTOs
     */
    public List<FlightResponse> toResponseList(List<Flight> flights) {
        if (flights == null) {
            return null;
        }

        return flights.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Map Crew entity to CrewInfo DTO
     */
    private FlightResponse.CrewInfo mapCrewToCrewInfo(Crew crew) {
        if (crew == null) {
            return null;
        }

        return new FlightResponse.CrewInfo(
                crew.getCrewId(),
                crew.getCrewCode(),
                crew.getName(),
                crew.getPosition().name()
        );
    }
}
