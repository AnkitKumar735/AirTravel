package com.airtravel.flight_service.service;

import com.airtravel.flight_service.entity.Flight;
import com.airtravel.flight_service.repository.FlightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

/**
 * Flight Seat Service Implementation
 * Contains business logic for flight seat management operations
 */
@Service
@Transactional
public class FlightSeatService implements FlightSeatServiceInterface {

    @Autowired
    private FlightRepository flightRepository;

    @Override
    public Map<String, Object> bookSeats(Long flightId, String travelClass, Integer seatsToBook) {
        try {
            Flight flight = flightRepository.findById(flightId)
                    .orElseThrow(() -> new RuntimeException("Flight not found"));

            // Auto-update status if departure time has passed
            LocalDateTime now = LocalDateTime.now();
            if (flight.getStatus() == Flight.FlightStatus.SCHEDULED && flight.getDepartureTime().isBefore(now)) {
                flight.updateStatus(Flight.FlightStatus.DEPARTED);
                flightRepository.save(flight);
            }
            if (flight.getStatus() != Flight.FlightStatus.SCHEDULED) {
                throw new RuntimeException("Cannot book seats. Flight status is " + flight.getStatus());
            }

            if (travelClass == null || seatsToBook == null || seatsToBook <= 0) {
                throw new RuntimeException("Invalid request parameters");
            }

            Flight.TravelClass travelClassEnum;
            try {
                travelClassEnum = Flight.TravelClass.valueOf(travelClass.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid travel class: " + travelClass);
            }

            // Check availability
            if (!flight.hasAvailableSeats(travelClassEnum, seatsToBook)) {
                throw new RuntimeException("Not enough seats available in " + travelClassEnum.getDisplayName());
            }

            // Book seats
            flight.bookSeats(travelClassEnum, seatsToBook);
            flightRepository.save(flight);

            return Map.of(
                    "success", true,
                    "message", "Seats booked successfully",
                    "flightId", flightId,
                    "travelClass", travelClassEnum.getDisplayName(),
                    "seatsBooked", seatsToBook,
                    "remainingSeats", getAvailableSeatsForClass(flight, travelClassEnum)
            );

        } catch (Exception e) {
            return Map.of(
                    "success", false,
                    "message", "Error booking seats: " + e.getMessage()
            );
        }
    }

    @Override
    public Map<String, Object> releaseSeats(Long flightId, String travelClass, Integer seatsToRelease) {
        try {
            Flight flight = flightRepository.findById(flightId)
                    .orElseThrow(() -> new RuntimeException("Flight not found"));

            // Prevent releasing seats after departure (could be adjusted for cancellations)
            if (flight.getStatus() == Flight.FlightStatus.DEPARTED || flight.getStatus() == Flight.FlightStatus.ARRIVED) {
                throw new RuntimeException("Cannot release seats for a flight that has departed or arrived");
            }

            if (travelClass == null || seatsToRelease == null || seatsToRelease <= 0) {
                throw new RuntimeException("Invalid request parameters");
            }

            Flight.TravelClass travelClassEnum;
            try {
                travelClassEnum = Flight.TravelClass.valueOf(travelClass.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid travel class: " + travelClass);
            }

            // Release seats
            flight.releaseSeats(travelClassEnum, seatsToRelease);
            flightRepository.save(flight);

            return Map.of(
                    "success", true,
                    "message", "Seats released successfully",
                    "flightId", flightId,
                    "travelClass", travelClassEnum.getDisplayName(),
                    "seatsReleased", seatsToRelease,
                    "availableSeats", getAvailableSeatsForClass(flight, travelClassEnum)
            );

        } catch (Exception e) {
            return Map.of(
                    "success", false,
                    "message", "Error releasing seats: " + e.getMessage()
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getFlightDetailsForBooking(Long flightId) {
        try {
            Flight flight = flightRepository.findById(flightId)
                    .orElseThrow(() -> new RuntimeException("Flight not found"));
            LocalDateTime now = LocalDateTime.now();
            if (flight.getStatus() == Flight.FlightStatus.SCHEDULED && flight.getDepartureTime().isBefore(now)) {
                flight.updateStatus(Flight.FlightStatus.DEPARTED);
                flightRepository.save(flight);
            }

            if (flight.getStatus() != Flight.FlightStatus.SCHEDULED) {
                return Map.of(
                        "success", false,
                        "message", "Flight is not available for booking"
                );
            }

            Map<String, Object> flightDetails = Map.of(
                    "flightId", flight.getFlightId(),
                    "flightNumber", flight.getFlightNumber(),
                    "origin", flight.getOriginCity(),
                    "destination", flight.getDestinationCity(),
                    "departureTime", flight.getDepartureTime().toString(),
                    "arrivalTime", flight.getArrivalTime().toString(),
                    "status", flight.getStatus().toString(),
                    "classAvailability", flight.getClassAvailability()
            );

            return Map.of(
                    "success", true,
                    "flight", flightDetails
            );

        } catch (Exception e) {
            return Map.of(
                    "success", false,
                    "message", e.getMessage()
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Flight> getFlightById(Long flightId) {
        return flightRepository.findById(flightId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkSeatAvailability(Long flightId, String travelClass, Integer seatsNeeded) {
        Optional<Flight> flightOpt = flightRepository.findById(flightId);
        if (flightOpt.isEmpty()) {
            return false;
        }

        Flight flight = flightOpt.get();
        try {
            Flight.TravelClass travelClassEnum = Flight.TravelClass.valueOf(travelClass.toUpperCase());
            return flight.hasAvailableSeats(travelClassEnum, seatsNeeded);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public int getAvailableSeatsForClass(Long flightId, String travelClass) {
        Optional<Flight> flightOpt = flightRepository.findById(flightId);
        if (flightOpt.isEmpty()) {
            return 0;
        }

        Flight flight = flightOpt.get();
        try {
            Flight.TravelClass travelClassEnum = Flight.TravelClass.valueOf(travelClass.toUpperCase());
            return getAvailableSeatsForClass(flight, travelClassEnum);
        } catch (IllegalArgumentException e) {
            return 0;
        }
    }

    // Helper method
    private int getAvailableSeatsForClass(Flight flight, Flight.TravelClass travelClass) {
        return switch (travelClass) {
            case ECONOMY -> flight.getAvailableEconomySeats();
            case BUSINESS -> flight.getAvailableBusinessSeats();
            case FIRST_CLASS -> flight.getAvailableFirstClassSeats();
        };
    }
}
