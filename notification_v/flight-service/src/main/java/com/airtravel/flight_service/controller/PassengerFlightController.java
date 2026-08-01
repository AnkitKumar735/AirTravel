package com.airtravel.flight_service.controller;

import com.airtravel.flight_service.service.PassengerFlightServiceInterface;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

/**
 * Passenger Flight Search Controller for Epic 4 - Feature 4.1
 * Provides flight search functionality for passengers
 */
@RestController
@RequestMapping("/api/passenger/flights")
@Tag(name = "Passenger Flight Search", description = "Flight search APIs for passengers")
public class PassengerFlightController {

    @Autowired
    private PassengerFlightServiceInterface passengerFlightService;

    /**
     * Search flights by criteria (Public access for passengers)
     * Story 4.1.1: Search for flights by date and destination
     */
    @GetMapping("/search")
    @Operation(summary = "Search available flights",
            description = "Search flights by origin, destination, date and travel class")
    public ResponseEntity<Map<String, Object>> searchFlights(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate departureDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate returnDate,
            @RequestParam(defaultValue = "1") int passengers,
            @RequestParam(defaultValue = "ECONOMY") String travelClass,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "departureTime") String sortBy) {

        Map<String, Object> result = passengerFlightService.searchFlights(
                origin, destination, departureDate, returnDate, passengers,
                travelClass, page, size, sortBy);

        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * Get flight details with class availability (Public access)
     */
    @GetMapping("/{flightId}/details")
    @Operation(summary = "Get flight details",
            description = "Get detailed flight information with class availability")
    public ResponseEntity<Map<String, Object>> getFlightDetails(@PathVariable Long flightId) {
        Map<String, Object> result = passengerFlightService.getFlightDetails(flightId);

        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * Get popular destinations (Public access)
     */
    @GetMapping("/destinations/popular")
    @Operation(summary = "Get popular destinations",
            description = "Get list of popular destinations")
    public ResponseEntity<Map<String, Object>> getPopularDestinations() {
        Map<String, Object> result = passengerFlightService.getPopularDestinations();

        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * Get travel classes and pricing for a flight (Public access)
     */
    @GetMapping("/{flightId}/classes")
    @Operation(summary = "Get flight classes",
            description = "Get available travel classes and pricing for a flight")
    public ResponseEntity<Map<String, Object>> getFlightClasses(@PathVariable Long flightId) {
        Map<String, Object> result = passengerFlightService.getFlightClasses(flightId);

        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }
}
